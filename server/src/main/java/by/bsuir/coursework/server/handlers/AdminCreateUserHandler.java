package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.Passwords;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.SQLException;

public class AdminCreateUserHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Только администратор");

        String username = str(req.getPayload().get("username"));
        String password = str(req.getPayload().get("password"));
        UserRole role = (UserRole) req.getPayload().get("role");
        String contact = str(req.getPayload().get("contact"));
        String lastName = str(req.getPayload().get("lastName"));
        String firstName = str(req.getPayload().get("firstName"));
        String city = str(req.getPayload().get("city"));
        Object activeObj = req.getPayload().get("active");
        boolean active = !(activeObj instanceof Boolean) || (Boolean) activeObj;

        if (username.isEmpty()) throw new ValidationException("Логин обязателен");
        if (password.length() < 4) throw new ValidationException("Пароль минимум 4 символа");
        if (role == null) role = UserRole.STAFF;

        String salt = Passwords.randomSalt();
        String hash = Passwords.hash(password, salt);
        String displayName = (lastName + (lastName.isEmpty() || firstName.isEmpty() ? "" : " ") + firstName).trim();

        try (PreparedStatement ps = db.c().prepareStatement(
                "INSERT INTO users(username, salt, password_hash, role, is_banned, display_name, avatar_base64, contact, last_name, first_name, city, is_active) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, salt);
            ps.setString(3, hash);
            ps.setString(4, role.name());
            ps.setInt(5, 0);
            ps.setString(6, displayName);
            ps.setString(7, "");
            ps.setString(8, contact);
            ps.setString(9, lastName);
            ps.setString(10, firstName);
            ps.setString(11, city);
            ps.setInt(12, active ? 1 : 0);
            ps.executeUpdate();
            return Response.ok("Пользователь создан");
        } catch (SQLException e) {
            String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (msg.contains("unique") || msg.contains("constraint") || msg.contains("users.username")) {
                throw new ValidationException("Пользователь с таким логином уже существует");
            }
            throw e;
        }
    }

    private static String str(Object o) {
        return o == null ? "" : String.valueOf(o).trim();
    }
}
