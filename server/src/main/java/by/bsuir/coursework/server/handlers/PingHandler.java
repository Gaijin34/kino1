package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

public class PingHandler implements CommandHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) {
        return Response.ok("pong");
    }
}
