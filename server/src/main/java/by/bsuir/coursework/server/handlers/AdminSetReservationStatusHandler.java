package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.*;
import java.time.LocalDateTime;

public class AdminSetReservationStatusHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Доступ только для ADMIN");

        Object idObj = req.getPayload().get("reservationId");
        if (!(idObj instanceof Long)) throw new ValidationException("reservationId обязателен (Long)");
        long rid = (Long) idObj;

        String newStatus = (String) req.getPayload().get("status");
        if (newStatus == null) throw new ValidationException("status обязателен");


        newStatus = newStatus.trim().toUpperCase();

        Connection c = db.c();
        c.setAutoCommit(false);
        try {
            String curStatus;
            int amount;
            try (PreparedStatement ps = c.prepareStatement("SELECT status, total_price_cents FROM reservations WHERE id=?")) {
                ps.setLong(1, rid);
                ResultSet rs = ps.executeQuery();
                if (!rs.next()) return Response.error("Бронь не найдена");
                curStatus = rs.getString(1);
                amount = rs.getInt(2);
            }


            if ("CANCELED".equals(newStatus)) {
                if (!"CREATED".equals(curStatus)) return Response.error("Нельзя отменить: статус " + curStatus);
                try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET status='CANCELED' WHERE id=?")) {
                    ps.setLong(1, rid);
                    ps.executeUpdate();
                }
                c.commit();
                return Response.ok("Бронь отменена администратором");
            }

            if ("PAID".equals(newStatus)) {
                if (!"CREATED".equals(curStatus)) return Response.error("Нельзя оплатить: статус " + curStatus);

                try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET status='PAID' WHERE id=?")) {
                    ps.setLong(1, rid);
                    ps.executeUpdate();
                }


                try (PreparedStatement ps = c.prepareStatement("SELECT id FROM payments WHERE reservation_id=?")) {
                    ps.setLong(1, rid);
                    ResultSet rs = ps.executeQuery();
                    if (!rs.next()) {
                        try (PreparedStatement ins = c.prepareStatement(
                                "INSERT INTO payments(reservation_id, amount_cents, paid_at, method) VALUES (?,?,?,?)")) {
                            ins.setLong(1, rid);
                            ins.setInt(2, amount);
                            ins.setString(3, LocalDateTime.now().toString());
                            ins.setString(4, "ADMIN");
                            ins.executeUpdate();
                        }
                    }
                }

                c.commit();
                return Response.ok("Бронь отмечена как оплаченная");
            }

            if ("REFUNDED".equals(newStatus)) {
                if (!"PAID".equals(curStatus)) return Response.error("Нельзя вернуть: статус " + curStatus);
                try (PreparedStatement ps = c.prepareStatement("UPDATE reservations SET status='REFUNDED' WHERE id=?")) {
                    ps.setLong(1, rid);
                    ps.executeUpdate();
                }
                c.commit();
                return Response.ok("Возврат выполнен");
            }

            return Response.error("Недопустимый статус: " + newStatus);
        } catch (Exception e) {
            c.rollback();
            throw e;
        } finally {
            c.setAutoCommit(true);
        }
    }
}
