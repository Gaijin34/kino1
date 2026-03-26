package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.Passwords;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProfileChangePasswordHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        Object oldObj = req.getPayload().get("oldPassword");
        Object newObj = req.getPayload().get("newPassword");
        if (!(oldObj instanceof String) || !(newObj instanceof String))
            throw new ValidationException("oldPassword/newPassword обязателены");

        String oldPassword = (String) oldObj;
        String newPassword = (String) newObj;

        if (newPassword.length() < 4) throw new ValidationException("Пароль слишком короткий (>=4)");

        String salt;
        String hash;
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT salt, password_hash, COALESCE(is_banned,0) AS is_banned FROM users WHERE id=?")) {
            ps.setLong(1, p.userId);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new AuthException("Пользователь не найден");
            if (rs.getInt("is_banned") != 0) throw new AuthException("Пользователь заблокирован");
            salt = rs.getString("salt");
            hash = rs.getString("password_hash");
        }

        String calc = Passwords.hash(oldPassword, salt);
        if (!hash.equals(calc)) throw new AuthException("Старый пароль неверный");

        String newSalt = Passwords.randomSalt();
        String newHash = Passwords.hash(newPassword, newSalt);

        try (PreparedStatement ps = db.c().prepareStatement("UPDATE users SET salt=?, password_hash=? WHERE id=?")) {
            ps.setString(1, newSalt);
            ps.setString(2, newHash);
            ps.setLong(3, p.userId);
            ps.executeUpdate();
        }

        return Response.ok("Пароль изменён");
    }
}
