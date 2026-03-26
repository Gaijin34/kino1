package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;

public class AdminSetUserBannedHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Доступ только для ADMIN");

        Object idObj = req.getPayload().get("userId");
        if (!(idObj instanceof Long)) throw new ValidationException("userId обязателен (Long)");
        long userId = (Long) idObj;

        Object bannedObj = req.getPayload().get("banned");
        if (!(bannedObj instanceof Boolean)) throw new ValidationException("banned обязателен (Boolean)");
        boolean banned = (Boolean) bannedObj;

        if (userId == p.userId) throw new ValidationException("Нельзя забанить самого себя");

        try (PreparedStatement ps = db.c().prepareStatement("UPDATE users SET is_banned=? WHERE id=?")) {
            ps.setInt(1, banned ? 1 : 0);
            ps.setLong(2, userId);
            int n = ps.executeUpdate();
            if (n == 0) return Response.error("Пользователь не найден");
        }
        return Response.ok(banned ? "Пользователь заблокирован" : "Блокировка снята");
    }
}
