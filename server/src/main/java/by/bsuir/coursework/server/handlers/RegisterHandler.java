package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.ValidationException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.Passwords;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.SQLException;


public class RegisterHandler extends AbstractHandler {

    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        String username = (String) req.getPayload().get("username");
        String password = (String) req.getPayload().get("password");

        if (username == null || username.trim().isEmpty()) {
            throw new ValidationException("username обязателен");
        }
        username = username.trim();
        if (username.length() < 3) {
            throw new ValidationException("username минимум 3 символа");
        }
        if (password == null || password.length() < 4) {
            throw new ValidationException("password минимум 4 символа");
        }

        String salt = Passwords.randomSalt();
        String hash = Passwords.hash(password, salt);

        try (PreparedStatement ps = db.c().prepareStatement(
                "INSERT INTO users(username, salt, password_hash, role, is_banned, display_name, avatar_base64, contact, last_name, first_name, city, is_active) VALUES (?,?,?,?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, username);
            ps.setString(2, salt);
            ps.setString(3, hash);
            ps.setString(4, UserRole.GUEST.name());
            ps.setInt(5, 0);
            ps.setString(6, "");
            ps.setString(7, "");
            ps.setString(8, username);
            ps.setString(9, "");
            ps.setString(10, "");
            ps.setString(11, "");
            ps.setInt(12, 1);
            ps.executeUpdate();
            return Response.ok("Регистрация успешна");
        } catch (SQLException e) {

            String msg = e.getMessage() != null ? e.getMessage().toLowerCase() : "";
            if (msg.contains("unique") || msg.contains("constraint") || msg.contains("users.username")) {
                throw new ValidationException("Пользователь с таким логином уже существует");
            }
            throw e;
        }
    }
}
