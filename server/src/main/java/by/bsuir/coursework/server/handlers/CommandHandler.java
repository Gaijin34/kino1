package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;


public interface CommandHandler {
    Response handle(Request req, Database db, SessionManager sessions) throws Exception;
}
