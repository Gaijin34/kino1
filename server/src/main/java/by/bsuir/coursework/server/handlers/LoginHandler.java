package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.Passwords;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        String username = (String) req.getPayload().get("username");
        String password = (String) req.getPayload().get("password");
        if (username == null || password == null) throw new AuthException("Введите логин и пароль");

        try (PreparedStatement ps = db.c().prepareStatement("SELECT id, salt, password_hash, role, COALESCE(is_banned,0) AS is_banned, COALESCE(is_active,1) AS is_active FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) throw new AuthException("Неверный логин или пароль");
            long id = rs.getLong("id");
            String salt = rs.getString("salt");
            String hash = rs.getString("password_hash");
            String role = rs.getString("role");
            int bannedInt = 0;
            try { bannedInt = rs.getInt("is_banned"); } catch (Exception ignored) {}
            if (bannedInt != 0) throw new AuthException("Пользователь заблокирован (ban)");
            int activeInt = 1;
            try { activeInt = rs.getInt("is_active"); } catch (Exception ignored) {}
            if (activeInt == 0) throw new AuthException("Пользователь деактивирован");

            if (!Passwords.hash(password, salt).equals(hash)) throw new AuthException("Неверный логин или пароль");

            UserRole r = UserRole.valueOf(role);
            String token = sessions.create(id, username, r);
            return Response.ok("Вход выполнен").put("token", token).put("role", r).put("username", username);
        }
    }
}
