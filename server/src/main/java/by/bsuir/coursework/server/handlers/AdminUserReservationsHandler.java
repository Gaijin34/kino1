package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AdminUserReservationsHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Доступ только для ADMIN");

        Object idObj = req.getPayload().get("userId");
        if (!(idObj instanceof Long)) throw new ValidationException("userId обязателен (Long)");
        long userId = (Long) idObj;

        List<ReservationDto> list = new ArrayList<ReservationDto>();
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT r.id, r.status, r.total_price_cents, s.id as session_id, s.start_time, m.title as movie_title " +
                        "FROM reservations r " +
                        "JOIN sessions s ON s.id=r.session_id " +
                        "JOIN movies m ON m.id=s.movie_id " +
                        "WHERE r.user_id=? " +
                        "ORDER BY r.created_at DESC")) {
            ps.setLong(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                ReservationDto dto = new ReservationDto();
                dto.id = rs.getLong("id");
                dto.status = rs.getString("status");
                dto.totalPriceCents = rs.getInt("total_price_cents");
                dto.sessionId = rs.getLong("session_id");
                dto.sessionStartIso = rs.getString("start_time");
                dto.movieTitle = rs.getString("movie_title");
                dto.seats = new ArrayList<SeatDto>();
                list.add(dto);
            }
        }


        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT reservation_id, seat_row, seat_col FROM reserved_seats WHERE reservation_id=?")) {
            for (ReservationDto r : list) {
                ps.setLong(1, r.id);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    r.seats.add(new SeatDto(rs.getInt(2), rs.getInt(3)));
                }
            }
        }

        return Response.ok().put("reservations", list);
    }
}
