package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class SearchMoviesHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        String q = (String) req.getPayload().get("query");
        if (q == null) q = "";
        q = "%" + q.toLowerCase().trim() + "%";

        List<MovieDto> list = new ArrayList<MovieDto>();
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT id, title, duration_min, rating, description, poster_path FROM movies WHERE lower(title) LIKE ? ORDER BY title")) {
            ps.setString(1, q);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new MovieDto(
                        rs.getLong("id"),
                        rs.getString("title"),
                        rs.getInt("duration_min"),
                        rs.getString("rating"),
                        rs.getString("description"), rs.getString("poster_path")));
            }
        }
        return Response.ok().put("movies", list);
    }
}
