package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;

public class ProfileUpdateAvatarHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        Object ab = req.getPayload().get("avatarBase64");
        if (!(ab instanceof String)) throw new ValidationException("avatarBase64 обязателен (String)");
        String avatarBase64 = (String) ab;

        if (avatarBase64.length() > 300_000) throw new ValidationException("Аватар слишком большой. Выберите картинку поменьше.");

        try (PreparedStatement ps = db.c().prepareStatement("UPDATE users SET avatar_base64=? WHERE id=?")) {
            ps.setString(1, avatarBase64);
            ps.setLong(2, p.userId);
            ps.executeUpdate();
        }

        return Response.ok("Аватар обновлён");
    }
}
