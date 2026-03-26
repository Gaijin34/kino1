package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.HashSet;
import java.util.Set;

public class SessionSeatmapHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        Object idObj = req.getPayload().get("sessionId");
        if (!(idObj instanceof Long)) throw new ValidationException("sessionId обязателен (Long)");
        long sessionId = (Long) idObj;


        int rows = 0, cols = 0;
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT h.rows, h.cols FROM sessions s JOIN halls h ON h.id=s.hall_id WHERE s.id=?")) {
            ps.setLong(1, sessionId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return Response.error("Сеанс не найден");
            rows = rs.getInt(1);
            cols = rs.getInt(2);
        }

        Set<String> taken = new HashSet<String>();
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT rs.seat_row, rs.seat_col FROM reserved_seats rs " +
                        "JOIN reservations r ON r.id=rs.reservation_id " +
                        "WHERE r.session_id=? AND r.status IN ('CREATED','PAID')")) {
            ps.setLong(1, sessionId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                taken.add(rs.getInt(1) + ":" + rs.getInt(2));
            }
        }
        return Response.ok().put("rows", rows).put("cols", cols).put("taken", taken);
    }
}
