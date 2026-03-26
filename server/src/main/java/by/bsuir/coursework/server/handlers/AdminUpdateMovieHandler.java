package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;

public class AdminUpdateMovieHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long movieId = (Long) req.getPayload().get("movieId");
        String title = (String) req.getPayload().get("title");
        Integer duration = (Integer) req.getPayload().get("durationMin");
        String rating = (String) req.getPayload().get("rating");
        String description = (String) req.getPayload().get("description");
        String posterPath = (String) req.getPayload().get("posterPath");

        if (movieId == null) throw new ValidationException("movieId обязателен");
        if (title == null || title.trim().isEmpty()) throw new ValidationException("title обязателен");
        if (duration == null || duration <= 0) throw new ValidationException("durationMin обязателен (>0)");
        if (rating == null) rating = "NR";
        if (description == null) description = "";
        if (posterPath == null) posterPath = "";

        try (PreparedStatement ps = db.c().prepareStatement(
                "UPDATE movies SET title=?, duration_min=?, rating=?, description=?, poster_path=? WHERE id=?")) {
            ps.setString(1, title.trim());
            ps.setInt(2, duration);
            ps.setString(3, rating.trim());
            ps.setString(4, description);
            ps.setString(5, posterPath.trim());
            ps.setLong(6, movieId);
            int updated = ps.executeUpdate();
            if (updated == 0) throw new ValidationException("Фильм не найден");
        }
        return Response.ok("Фильм обновлен");
    }
}
