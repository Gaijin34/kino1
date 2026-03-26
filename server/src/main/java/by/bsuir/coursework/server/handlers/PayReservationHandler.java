package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.*;
import java.time.LocalDateTime;

public class PayReservationHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        Object idObj = req.getPayload().get("reservationId");
        if (!(idObj instanceof Long)) throw new ValidationException("reservationId обязателен (Long)");
        long rid = (Long) idObj;
        String method = (String) req.getPayload().get("method");
        if (method == null) method = "CARD";

        int amount;
        try (PreparedStatement ps = db.c().prepareStatement("SELECT status, total_price_cents FROM reservations WHERE id=? AND user_id=?")) {
            ps.setLong(1, rid);
            ps.setLong(2, p.userId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) return Response.error("Бронь не найдена");
            String status = rs.getString(1);
            amount = rs.getInt(2);
            if (!"CREATED".equals(status)) return Response.error("Нельзя оплатить: статус " + status);
        }

        Connection c = db.c();
        c.setAutoCommit(false);
        try {
            try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET status='PAID' WHERE id=? AND user_id=?")) {
                ps.setLong(1, rid);
                ps.setLong(2, p.userId);
                ps.executeUpdate();
            }
            try (PreparedStatement ps = c.prepareStatement("INSERT INTO payments(reservation_id, amount_cents, paid_at, method) VALUES (?,?,?,?)")) {
                ps.setLong(1, rid);
                ps.setInt(2, amount);
                ps.setString(3, LocalDateTime.now().toString());
                ps.setString(4, method);
                ps.executeUpdate();
            }
            c.commit();
            return Response.ok("Оплата прошла").put("amountCents", amount);
        } catch (Exception e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }
}
