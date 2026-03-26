package by.bsuir.coursework.server.security;

import by.bsuir.coursework.common.UserRole;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;


public class SessionManager {

    public static class Principal {
        public final long userId;
        public final String username;
        public final UserRole role;

        public Principal(long userId, String username, UserRole role) {
            this.userId = userId;
            this.username = username;
            this.role = role;
        }
    }

    private final Map<String, Principal> sessions = new ConcurrentHashMap<String, Principal>();

    public String create(long userId, String username, UserRole role) {
        String token = UUID.randomUUID().toString();
        sessions.put(token, new Principal(userId, username, role));
        return token;
    }

    public Principal get(String token) {
        if (token == null) return null;
        return sessions.get(token);
    }

    public void remove(String token) {
        if (token != null) sessions.remove(token);
    }
}
