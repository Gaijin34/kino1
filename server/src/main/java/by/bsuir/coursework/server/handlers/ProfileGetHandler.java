package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.common.dto.UserProfileDto;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class ProfileGetHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);

        UserProfileDto dto = new UserProfileDto();
        try (PreparedStatement ps = db.c().prepareStatement(
                "SELECT id, username, role, COALESCE(is_banned,0) AS is_banned, " +
                        "COALESCE(display_name,'') AS display_name, COALESCE(avatar_base64,'') AS avatar_base64 " +
                        "FROM users WHERE id=?")) {
            ps.setLong(1, p.userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                dto.id = rs.getLong("id");
                dto.username = rs.getString("username");
                dto.role = UserRole.valueOf(rs.getString("role"));
                dto.banned = rs.getInt("is_banned") != 0;
                dto.displayName = rs.getString("display_name");
                dto.avatarBase64 = rs.getString("avatar_base64");
            }
        }

        return Response.ok().put("profile", dto);
    }
}
