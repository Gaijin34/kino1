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

public class AdminCreateMovieHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        String title = (String) req.getPayload().get("title");
        Integer duration = (Integer) req.getPayload().get("durationMin");
        String rating = (String) req.getPayload().get("rating");
        String description = (String) req.getPayload().get("description");
        String posterPath = (String) req.getPayload().get("posterPath");

        if (title == null || title.trim().isEmpty()) throw new ValidationException("title обязателен");
        if (duration == null || duration <= 0) throw new ValidationException("durationMin обязателен (>0)");
        if (rating == null) rating = "NR";
        if (description == null) description = "";
        if (posterPath == null) posterPath = "";

        try (PreparedStatement ps = db.c().prepareStatement(
                "INSERT INTO movies(title, duration_min, rating, description, poster_path) VALUES (?,?,?,?,?)",
                Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, title.trim());
            ps.setInt(2, duration);
            ps.setString(3, rating);
            ps.setString(4, description);
            ps.setString(5, posterPath.trim());
            ps.executeUpdate();
            java.sql.ResultSet keys = ps.getGeneratedKeys();
            long id = keys.next() ? keys.getLong(1) : -1;
            return Response.ok("Фильм добавлен").put("movieId", id);
        }
    }
}
