package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.ResultSet;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ListMoviesHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        List<MovieDto> list = new ArrayList<MovieDto>();
        try (Statement st = db.c().createStatement()) {
            ResultSet rs = st.executeQuery("SELECT id, title, duration_min, rating, description, poster_path FROM movies ORDER BY title");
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
