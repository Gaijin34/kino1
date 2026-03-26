package by.bsuir.coursework.server.net;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.handlers.CommandDispatcher;
import by.bsuir.coursework.server.security.SessionManager;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;


public class ClientHandler implements Runnable {

    private final Socket socket;
    private final Database db;
    private final SessionManager sessions;

    public ClientHandler(Socket socket, Database db, SessionManager sessions) {
        this.socket = socket;
        this.db = db;
        this.sessions = sessions;
    }

    @Override
    public void run() {
        try (Socket s = socket;
             ObjectOutputStream out = new ObjectOutputStream(s.getOutputStream());
             ObjectInputStream in = new ObjectInputStream(s.getInputStream())) {

            CommandDispatcher dispatcher = new CommandDispatcher(db, sessions);

            while (true) {
                Object obj = in.readObject();
                if (!(obj instanceof Request)) {
                    out.writeObject(Response.error("Invalid request object"));
                    out.flush();
                    continue;
                }

                Request req = (Request) obj;
                Response resp = dispatcher.dispatch(req);
                out.writeObject(resp);
                out.flush();
            }
        } catch (Exception e) {

        }
    }
}
