package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class MovieDetailsHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        Object idObj = req.getPayload().get("movieId");
        if (!(idObj instanceof Long)) throw new ValidationException("movieId обязателен (Long)");
        long id = (Long) idObj;

        try (PreparedStatement ps = db.c().prepareStatement("SELECT id, title, duration_min, rating, description, poster_path FROM movies WHERE id=?")) {
            ps.setLong(1, id);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return Response.error("Фильм не найден");
            MovieDto m = new MovieDto(rs.getLong("id"), rs.getString("title"), rs.getInt("duration_min"),
                    rs.getString("rating"), rs.getString("description"), rs.getString("poster_path"));
            return Response.ok().put("movie", m);
        }
    }
}
