package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AdminDeleteMovieHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long movieId = (Long) req.getPayload().get("movieId");
        if (movieId == null || movieId <= 0) throw new ValidationException("movieId обязателен");

        String title = null;
        try (PreparedStatement ps = db.c().prepareStatement("SELECT title FROM movies WHERE id=?")) {
            ps.setLong(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) throw new ValidationException("Фильм не найден");
                title = rs.getString(1);
            }
        }

        int sessionsCount = 0;
        try (PreparedStatement ps = db.c().prepareStatement("SELECT COUNT(*) FROM sessions WHERE movie_id=?")) {
            ps.setLong(1, movieId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) sessionsCount = rs.getInt(1);
            }
        }

        if (sessionsCount > 0) {
            int reservationsCount = 0;
            try (PreparedStatement ps = db.c().prepareStatement(
                    "SELECT COUNT(*) FROM reservations r JOIN sessions s ON s.id=r.session_id WHERE s.movie_id=?")) {
                ps.setLong(1, movieId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) reservationsCount = rs.getInt(1);
                }
            }
            if (reservationsCount > 0) {
                throw new ValidationException("Нельзя удалить фильм: по нему уже есть сеансы и брони. Сначала удалите или закройте связанные сеансы.");
            }
            throw new ValidationException("Нельзя удалить фильм: у него есть созданные сеансы. Сначала удалите все сеансы этого фильма.");
        }

        try (PreparedStatement ps = db.c().prepareStatement("DELETE FROM movies WHERE id=?")) {
            ps.setLong(1, movieId);
            int deleted = ps.executeUpdate();
            if (deleted == 0) throw new ValidationException("Фильм не найден");
        }

        return Response.ok("Фильм удален").put("movieTitle", title);
    }
}
