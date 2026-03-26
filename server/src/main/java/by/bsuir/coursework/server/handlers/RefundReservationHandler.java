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

public class RefundReservationHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role == UserRole.GUEST) throw new AuthException("Возврат доступен сотруднику/админу");

        Object idObj = req.getPayload().get("reservationId");
        if (!(idObj instanceof Long)) throw new ValidationException("reservationId обязателен (Long)");
        long rid = (Long) idObj;

        String status;
        try (PreparedStatement ps = db.c().prepareStatement("SELECT status FROM reservations WHERE id=?")) {
            ps.setLong(1, rid);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return Response.error("Бронь не найдена");
            status = rs.getString(1);
            if (!"PAID".equals(status)) return Response.error("Нельзя вернуть: статус " + status);
        }

        try (PreparedStatement ps = db.c().prepareStatement("UPDATE reservations SET status='REFUNDED' WHERE id=?")) {
            ps.setLong(1, rid);
            ps.executeUpdate();
        }
        return Response.ok("Возврат выполнен");
    }
}
