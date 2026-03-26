package by.bsuir.coursework.server;

import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.net.ClientHandler;
import by.bsuir.coursework.server.net.ServerConfig;
import by.bsuir.coursework.server.security.SessionManager;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class CinemaServer {

    public static void main(String[] args) {
        String configPath = (args.length > 0 && args[0] != null && !args[0].trim().isEmpty())
                ? args[0].trim()
                : "server.properties";

        Properties p = new Properties();

        boolean loaded = loadFromFileSystem(p, configPath);
        if (!loaded) {
            loaded = loadFromResources(p, "server.properties");
        }

        if (!loaded) {
            System.err.println("FATAL: cannot load server configuration.");
            System.err.println("Tried filesystem path: " + new File(configPath).getAbsolutePath());
            System.err.println("Tried classpath resource: server.properties");
            return;
        }

        ServerConfig cfg = ServerConfig.from(p);
        System.out.println("Starting server on " + cfg.host + ":" + cfg.port);
        if ("mysql".equalsIgnoreCase(cfg.dbType)) {
            System.out.println("DB: " + cfg.dbUrl + " (user=" + cfg.dbUser + ")");
        } else {
            System.out.println("DB: jdbc:sqlite:" + cfg.dbPath);
        }

        Database db = Database.getInstance(cfg);
        db.migrate();
        db.seedAdminIfNeeded(cfg.seedAdminUsername, cfg.seedAdminPassword);

        ExecutorService pool = Executors.newFixedThreadPool(cfg.threads);
        SessionManager sessions = new SessionManager();

        try (ServerSocket ss = new ServerSocket(cfg.port)) {
            while (true) {
                Socket socket = ss.accept();
                pool.submit(new ClientHandler(socket, db, sessions));
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        } finally {
            pool.shutdownNow();
            db.close();
        }
    }

    private static boolean loadFromFileSystem(Properties p, String configPath) {
        File f = new File(configPath);
        if (!f.exists() || !f.isFile()) return false;

        try (FileInputStream in = new FileInputStream(f)) {
            p.load(in);
            System.out.println("Loaded config from filesystem: " + f.getAbsolutePath());
            return true;
        } catch (IOException e) {
            System.err.println("Failed to read config from filesystem: " + f.getAbsolutePath());
            System.err.println("Reason: " + e.getMessage());
            return false;
        }
    }

    private static boolean loadFromResources(Properties p, String resourceName) {
        try (InputStream in = CinemaServer.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) return false;
            p.load(in);
            System.out.println("Loaded config from classpath resource: " + resourceName);
            return true;
        } catch (IOException e) {
            System.err.println("Failed to read config from classpath resource: " + resourceName);
            System.err.println("Reason: " + e.getMessage());
            return false;
        }
    }
}
