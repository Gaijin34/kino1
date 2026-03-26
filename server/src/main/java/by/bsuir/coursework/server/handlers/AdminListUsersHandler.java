package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.common.dto.UserDto;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class AdminListUsersHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role != UserRole.ADMIN) throw new AuthException("Доступ только для ADMIN");

        List<UserDto> users = new ArrayList<UserDto>();
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT id, username, role, COALESCE(is_banned,0) AS is_banned, " +
                        "COALESCE(contact,'') AS contact, COALESCE(last_name,'') AS last_name, " +
                        "COALESCE(first_name,'') AS first_name, COALESCE(city,'') AS city, " +
                        "COALESCE(is_active,1) AS is_active, COALESCE(display_name,'') AS display_name " +
                        "FROM users ORDER BY id")) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                UserDto u = new UserDto();
                u.id = rs.getLong("id");
                u.username = rs.getString("username");
                u.role = UserRole.valueOf(rs.getString("role"));
                u.banned = rs.getInt("is_banned") != 0;
                u.contact = rs.getString("contact");
                u.lastName = rs.getString("last_name");
                u.firstName = rs.getString("first_name");
                u.city = rs.getString("city");
                u.active = rs.getInt("is_active") != 0;
                u.displayName = rs.getString("display_name");
                users.add(u);
            }
        }
        return Response.ok().put("users", users);
    }
}
