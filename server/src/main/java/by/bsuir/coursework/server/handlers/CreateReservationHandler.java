package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;
import by.bsuir.coursework.server.service.Pricing;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.List;

public class CreateReservationHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        Object sidObj = req.getPayload().get("sessionId");
        if (!(sidObj instanceof Long)) throw new ValidationException("sessionId обязателен (Long)");
        long sessionId = (Long) sidObj;

        @SuppressWarnings("unchecked")
        List<SeatDto> seats = (List<SeatDto>) req.getPayload().get("seats");
        if (seats == null || seats.isEmpty()) throw new ValidationException("Выберите места");


        int basePrice;
        int hallRows;
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT s.base_price_cents, h.rows " +
                        "FROM sessions s " +
                        "JOIN halls h ON h.id = s.hall_id " +
                        "WHERE s.id=?")) {
            ps.setLong(1, sessionId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new ValidationException("Сеанс не найден");
            basePrice = rs.getInt(1);
            hallRows = rs.getInt(2);
        }


        Connection c = db.c();
        c.setAutoCommit(false);
        try {
            java.util.HashSet<String> taken = new java.util.HashSet<String>();
            try (PreparedStatement ps = c.prepareStatement(
                    "SELECT rs.seat_row, rs.seat_col FROM reserved_seats rs " +
                            "JOIN reservations r ON r.id=rs.reservation_id " +
                            "WHERE r.session_id=? AND r.status IN ('CREATED','PAID')")) {
                ps.setLong(1, sessionId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) taken.add(rs.getInt(1) + ":" + rs.getInt(2));
            }

            for (SeatDto seat : seats) {
                String key = seat.row + ":" + seat.col;
                if (taken.contains(key)) throw new ValidationException("Место уже занято: " + key);

                if (seat.row < 1 || seat.row > hallRows) {
                    throw new ValidationException("Некорректный ряд: " + seat.row);
                }
                if (seat.col < 1) {
                    throw new ValidationException("Некорректное место (col): " + seat.col);
                }
            }


            int total = Pricing.totalCents(basePrice, hallRows, seats);

            long reservationId;
            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reservations(user_id, session_id, created_at, status, total_price_cents) VALUES (?,?,?,?,?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setLong(1, p.userId);
                ps.setLong(2, sessionId);
                ps.setString(3, LocalDateTime.now().toString());
                ps.setString(4, "CREATED");
                ps.setInt(5, total);
                ps.executeUpdate();
                ResultSet keys = ps.getGeneratedKeys();
                if (!keys.next()) throw new SQLException("No generated id");
                reservationId = keys.getLong(1);
            }

            try (PreparedStatement ps = c.prepareStatement(
                    "INSERT INTO reserved_seats(reservation_id, seat_row, seat_col) VALUES (?,?,?)")) {
                for (SeatDto seat : seats) {
                    ps.setLong(1, reservationId);
                    ps.setInt(2, seat.row);
                    ps.setInt(3, seat.col);
                    ps.addBatch();
                }
                ps.executeBatch();
            }

            c.commit();
            return Response.ok("Бронь создана").put("reservationId", reservationId).put("totalCents", total);
        } catch (Exception e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }
}
