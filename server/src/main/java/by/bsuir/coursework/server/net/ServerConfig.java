package by.bsuir.coursework.server.net;

import java.util.Properties;

public class ServerConfig {
    public final String host;
    public final int port;
    public final String dbPath;
    public final int threads;

    public final String dbType;
    public final String dbUrl;
    public final String dbUser;
    public final String dbPassword;

    public final String seedAdminUsername;
    public final String seedAdminPassword;

    private ServerConfig(String host, int port, String dbPath, int threads,
                         String dbType, String dbUrl, String dbUser, String dbPassword,
                         String seedAdminUsername, String seedAdminPassword) {
        this.host = host;
        this.port = port;
        this.dbPath = dbPath;
        this.threads = threads;
        this.dbType = dbType;
        this.dbUrl = dbUrl;
        this.dbUser = dbUser;
        this.dbPassword = dbPassword;
        this.seedAdminUsername = seedAdminUsername;
        this.seedAdminPassword = seedAdminPassword;
    }

    public static ServerConfig from(Properties p) {
        String host = p.getProperty("host", "0.0.0.0");
        int port = Integer.parseInt(p.getProperty("port", "5555"));
        String dbPath = p.getProperty("db.path", "cinema.db");
        int threads = Integer.parseInt(p.getProperty("threads", "16"));

        String dbType = p.getProperty("db.type", "mysql");
        String dbUrl = p.getProperty("db.url",
                "jdbc:mysql://localhost:3306/cinema?useUnicode=true&characterEncoding=UTF-8&serverTimezone=UTC&useSSL=false&allowPublicKeyRetrieval=true");
        String dbUser = p.getProperty("db.user", "root");
        String dbPassword = p.getProperty("db.password", "root");

        String au = p.getProperty("seed.admin.username", "admin");
        String ap = p.getProperty("seed.admin.password", "admin123");
        return new ServerConfig(host, port, dbPath, threads, dbType, dbUrl, dbUser, dbPassword, au, ap);
    }
}
