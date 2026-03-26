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

public class AdminDeleteSessionHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        Long sessionId = (Long) req.getPayload().get("sessionId");
        if (sessionId == null) throw new ValidationException("sessionId обязателен");

        try (PreparedStatement chk = db.c().prepareStatement("SELECT COUNT(*) FROM reservations WHERE session_id=?")) {
            chk.setLong(1, sessionId);
            ResultSet rs = chk.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                throw new ValidationException("Нельзя удалить сеанс: уже есть бронирования");
            }
        }

        try (PreparedStatement ps = db.c().prepareStatement("DELETE FROM sessions WHERE id=?")) {
            ps.setLong(1, sessionId);
            int deleted = ps.executeUpdate();
            if (deleted == 0) throw new ValidationException("Сеанс не найден");
            return Response.ok("Сеанс удален");
        }
    }
}
