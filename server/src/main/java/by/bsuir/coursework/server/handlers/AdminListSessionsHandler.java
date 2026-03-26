package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.common.dto.SessionDto;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AdminListSessionsHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long movieId = (Long) req.getPayload().get("movieId");
        String sql = "SELECT s.id, s.movie_id, m.title as movie_title, h.name as hall_name, h.`rows` as hall_rows, h.`cols` as hall_cols, s.start_time, s.base_price_cents " +
                "FROM sessions s " +
                "JOIN movies m ON m.id=s.movie_id " +
                "JOIN halls h ON h.id=s.hall_id " +
                (movieId != null ? "WHERE s.movie_id=? " : "") +
                "ORDER BY s.start_time";

        List<SessionDto> list = new ArrayList<SessionDto>();
        try (PreparedStatement ps = db.c().prepareStatement(sql)) {
            if (movieId != null) ps.setLong(1, movieId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new SessionDto(
                        rs.getLong("id"),
                        rs.getLong("movie_id"),
                        rs.getString("movie_title"),
                        rs.getString("hall_name"),
                        rs.getInt("hall_rows"),
                        rs.getInt("hall_cols"),
                        rs.getString("start_time"),
                        rs.getInt("base_price_cents")));
            }
        }
        return Response.ok().put("sessions", list);
    }
}
