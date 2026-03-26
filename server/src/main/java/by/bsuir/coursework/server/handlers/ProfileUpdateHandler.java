package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;

public class ProfileUpdateHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        Object dn = req.getPayload().get("displayName");
        if (!(dn instanceof String)) throw new ValidationException("displayName обязателен");
        String displayName = ((String) dn).trim();
        if (displayName.length() > 50) throw new ValidationException("displayName слишком длинное (<=50)");

        try (PreparedStatement ps = db.c().prepareStatement("UPDATE users SET display_name=? WHERE id=?")) {
            ps.setString(1, displayName);
            ps.setLong(2, p.userId);
            ps.executeUpdate();
        }

        return Response.ok("Профиль обновлён");
    }
}
