package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.security.SessionManager;

public abstract class AbstractHandler implements CommandHandler {

    protected SessionManager.Principal requireAuth(Request req, SessionManager sessions) throws AuthException {
        SessionManager.Principal p = sessions.get(req.getSessionToken());
        if (p == null) throw new AuthException("Требуется авторизация");
        return p;
    }
}
