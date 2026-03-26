package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;

public class AdminUpdateSessionHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long sessionId = (Long) req.getPayload().get("sessionId");
        Long movieId = (Long) req.getPayload().get("movieId");
        Long hallId = (Long) req.getPayload().get("hallId");
        String startTimeIso = (String) req.getPayload().get("startTimeIso");
        Integer basePriceCents = (Integer) req.getPayload().get("basePriceCents");

        if (sessionId == null) throw new ValidationException("sessionId обязателен");
        if (movieId == null) throw new ValidationException("movieId обязателен");
        if (hallId == null) throw new ValidationException("hallId обязателен");
        if (startTimeIso == null || startTimeIso.trim().isEmpty()) throw new ValidationException("startTimeIso обязателен");
        if (basePriceCents == null || basePriceCents <= 0) throw new ValidationException("basePriceCents обязателен (>0)");

        try (PreparedStatement ps = db.c().prepareStatement(
                "UPDATE sessions SET movie_id=?, hall_id=?, start_time=?, base_price_cents=? WHERE id=?")) {
            ps.setLong(1, movieId);
            ps.setLong(2, hallId);
            ps.setString(3, startTimeIso);
            ps.setInt(4, basePriceCents);
            ps.setLong(5, sessionId);
            int updated = ps.executeUpdate();
            if (updated == 0) throw new ValidationException("Сеанс не найден");
            return Response.ok("Сеанс обновлен");
        }
    }
}
