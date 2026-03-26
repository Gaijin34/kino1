package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.Statement;

public class AdminCreateSessionHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long movieId = (Long) req.getPayload().get("movieId");
        Long hallId = (Long) req.getPayload().get("hallId");
        String startTimeIso = (String) req.getPayload().get("startTimeIso");
        Integer basePriceCents = (Integer) req.getPayload().get("basePriceCents");

        if (movieId == null) throw new ValidationException("movieId обязателен");
        if (hallId == null) throw new ValidationException("hallId обязателен");
        if (startTimeIso == null || startTimeIso.trim().isEmpty()) throw new ValidationException("startTimeIso обязателен");
        if (basePriceCents == null || basePriceCents <= 0) throw new ValidationException("basePriceCents обязателен (>0)");

        try (PreparedStatement ps = db.c().prepareStatement(
                "INSERT INTO sessions(movie_id, hall_id, start_time, base_price_cents) VALUES (?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, movieId);
            ps.setLong(2, hallId);
            ps.setString(3, startTimeIso);
            ps.setInt(4, basePriceCents);
            ps.executeUpdate();
            java.sql.ResultSet keys = ps.getGeneratedKeys();
            long id = keys.next() ? keys.getLong(1) : -1;
            return Response.ok("Сеанс добавлен").put("sessionId", id);
        }
    }
}
