package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class CancelReservationHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        Object idObj = req.getPayload().get("reservationId");
        if (!(idObj instanceof Long)) throw new ValidationException("reservationId обязателен (Long)");
        long rid = (Long) idObj;


        try (PreparedStatement ps = db.c().prepareStatement("SELECT status FROM reservations WHERE id=? AND user_id=?")) {
            ps.setLong(1, rid);
            ps.setLong(2, p.userId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return Response.error("Бронь не найдена");
            String status = rs.getString(1);
            if (!"CREATED".equals(status)) return Response.error("Нельзя отменить: статус " + status);
        }
        try (PreparedStatement ps = db.c().prepareStatement("UPDATE reservations SET status='CANCELED' WHERE id=? AND user_id=?")) {
            ps.setLong(1, rid);
            ps.setLong(2, p.userId);
            ps.executeUpdate();
        }
        return Response.ok("Бронь отменена");
    }
}
