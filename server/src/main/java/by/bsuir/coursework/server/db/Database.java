package by.bsuir.coursework.server.db;

import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.net.ServerConfig;
import by.bsuir.coursework.server.security.Passwords;

import java.sql.*;
import java.time.LocalDateTime;

public class Database {
    private static volatile Database instance;

    private final String dbType;
    private final String jdbcUrl;
    private final Connection connection;

    private Database(ServerConfig cfg) {
        try {
            this.dbType = cfg.dbType == null ? "sqlite" : cfg.dbType.trim().toLowerCase();
            if ("mysql".equals(this.dbType)) {
                try {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("MySQL driver not found", e);
                }
                this.jdbcUrl = cfg.dbUrl;
                this.connection = DriverManager.getConnection(cfg.dbUrl, cfg.dbUser, cfg.dbPassword);
            } else {
                try {
                    Class.forName("org.sqlite.JDBC");
                } catch (ClassNotFoundException e) {
                    throw new RuntimeException("SQLite driver not found", e);
                }
                this.jdbcUrl = "jdbc:sqlite:" + cfg.dbPath;
                this.connection = DriverManager.getConnection(this.jdbcUrl);
                try (Statement st = connection.createStatement()) {
                    st.execute("PRAGMA foreign_keys=ON");
                }
            }
            this.connection.setAutoCommit(true);
        } catch (SQLException e) {
            throw new RuntimeException("Cannot open DB: " + e.getMessage(), e);
        }
    }

    public static Database getInstance(ServerConfig cfg) {
        if (instance == null) {
            synchronized (Database.class) {
                if (instance == null) instance = new Database(cfg);
            }
        }
        return instance;
    }

    public Connection c() { return connection; }
    public String getDbType() { return dbType; }
    public boolean isMySql() { return "mysql".equals(dbType); }

    private String hallRowsExpr() { return isMySql() ? "`rows`" : "rows"; }
    private String hallColsExpr() { return isMySql() ? "`cols`" : "cols"; }

    public void migrate() {
        try {
            if (isMySql()) migrateMySql(); else migrateSqlite();
        } catch (SQLException e) {
            throw new RuntimeException("Migration failed: " + e.getMessage(), e);
        }
    }

    private void migrateSqlite() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("PRAGMA foreign_keys=ON");
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "username TEXT NOT NULL UNIQUE," +
                    "salt TEXT NOT NULL," +
                    "password_hash TEXT NOT NULL," +
                    "role TEXT NOT NULL," +
                    "is_banned INTEGER NOT NULL DEFAULT 0," +
                    "display_name TEXT NOT NULL DEFAULT ''," +
                    "avatar_base64 TEXT NOT NULL DEFAULT ''," +
                    "contact TEXT NOT NULL DEFAULT ''," +
                    "last_name TEXT NOT NULL DEFAULT ''," +
                    "first_name TEXT NOT NULL DEFAULT ''," +
                    "city TEXT NOT NULL DEFAULT ''," +
                    "is_active INTEGER NOT NULL DEFAULT 1" +
                    ")");
            ensureUsersColumnsSqlite(st);
            st.execute("CREATE TABLE IF NOT EXISTS movies (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "title TEXT NOT NULL," +
                    "duration_min INTEGER NOT NULL," +
                    "rating TEXT NOT NULL," +
                    "description TEXT NOT NULL," +
                    "poster_path TEXT NOT NULL DEFAULT ''" +
                    ")");
            ensureMoviesColumnsSqlite(st);
            st.execute("CREATE TABLE IF NOT EXISTS halls (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "name TEXT NOT NULL UNIQUE," +
                    "rows INTEGER NOT NULL," +
                    "cols INTEGER NOT NULL" +
                    ")");
            st.execute("CREATE TABLE IF NOT EXISTS sessions (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "movie_id INTEGER NOT NULL," +
                    "hall_id INTEGER NOT NULL," +
                    "start_time TEXT NOT NULL," +
                    "base_price_cents INTEGER NOT NULL," +
                    "FOREIGN KEY(movie_id) REFERENCES movies(id) ON DELETE RESTRICT," +
                    "FOREIGN KEY(hall_id) REFERENCES halls(id) ON DELETE RESTRICT" +
                    ")");
            st.execute("CREATE TABLE IF NOT EXISTS reservations (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "user_id INTEGER NOT NULL," +
                    "session_id INTEGER NOT NULL," +
                    "created_at TEXT NOT NULL," +
                    "status TEXT NOT NULL," +
                    "total_price_cents INTEGER NOT NULL," +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE RESTRICT," +
                    "FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE RESTRICT" +
                    ")");
            st.execute("CREATE TABLE IF NOT EXISTS reserved_seats (" +
                    "reservation_id INTEGER NOT NULL," +
                    "seat_row INTEGER NOT NULL," +
                    "seat_col INTEGER NOT NULL," +
                    "PRIMARY KEY(reservation_id, seat_row, seat_col)," +
                    "FOREIGN KEY(reservation_id) REFERENCES reservations(id) ON DELETE CASCADE" +
                    ")");
            st.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                    "reservation_id INTEGER NOT NULL UNIQUE," +
                    "amount_cents INTEGER NOT NULL," +
                    "paid_at TEXT NOT NULL," +
                    "method TEXT NOT NULL," +
                    "FOREIGN KEY(reservation_id) REFERENCES reservations(id) ON DELETE RESTRICT" +
                    ")");
            seedHalls(st);
        }
    }

    private void migrateMySql() throws SQLException {
        try (Statement st = connection.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS users (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "username VARCHAR(100) NOT NULL UNIQUE," +
                    "salt VARCHAR(255) NOT NULL," +
                    "password_hash VARCHAR(255) NOT NULL," +
                    "role VARCHAR(32) NOT NULL," +
                    "is_banned TINYINT(1) NOT NULL DEFAULT 0," +
                    "display_name VARCHAR(255) NOT NULL DEFAULT ''," +
                    "avatar_base64 LONGTEXT NOT NULL," +
                    "contact VARCHAR(255) NOT NULL DEFAULT ''," +
                    "last_name VARCHAR(255) NOT NULL DEFAULT ''," +
                    "first_name VARCHAR(255) NOT NULL DEFAULT ''," +
                    "city VARCHAR(255) NOT NULL DEFAULT ''," +
                    "is_active TINYINT(1) NOT NULL DEFAULT 1" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            ensureUsersColumnsMySql();
            st.execute("CREATE TABLE IF NOT EXISTS movies (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "title VARCHAR(255) NOT NULL," +
                    "duration_min INT NOT NULL," +
                    "rating VARCHAR(32) NOT NULL," +
                    "description TEXT NOT NULL," +
                    "poster_path VARCHAR(512) NOT NULL DEFAULT ''" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            ensureMoviesColumnsMySql();
            st.execute("CREATE TABLE IF NOT EXISTS halls (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "name VARCHAR(100) NOT NULL UNIQUE," +
                    "`rows` INT NOT NULL," +
                    "`cols` INT NOT NULL" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.execute("CREATE TABLE IF NOT EXISTS sessions (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "movie_id BIGINT NOT NULL," +
                    "hall_id BIGINT NOT NULL," +
                    "start_time VARCHAR(32) NOT NULL," +
                    "base_price_cents INT NOT NULL," +
                    "FOREIGN KEY(movie_id) REFERENCES movies(id) ON DELETE RESTRICT," +
                    "FOREIGN KEY(hall_id) REFERENCES halls(id) ON DELETE RESTRICT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.execute("CREATE TABLE IF NOT EXISTS reservations (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "user_id BIGINT NOT NULL," +
                    "session_id BIGINT NOT NULL," +
                    "created_at VARCHAR(32) NOT NULL," +
                    "status VARCHAR(32) NOT NULL," +
                    "total_price_cents INT NOT NULL," +
                    "FOREIGN KEY(user_id) REFERENCES users(id) ON DELETE RESTRICT," +
                    "FOREIGN KEY(session_id) REFERENCES sessions(id) ON DELETE RESTRICT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.execute("CREATE TABLE IF NOT EXISTS reserved_seats (" +
                    "reservation_id BIGINT NOT NULL," +
                    "seat_row INT NOT NULL," +
                    "seat_col INT NOT NULL," +
                    "PRIMARY KEY(reservation_id, seat_row, seat_col)," +
                    "FOREIGN KEY(reservation_id) REFERENCES reservations(id) ON DELETE CASCADE" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.execute("CREATE TABLE IF NOT EXISTS payments (" +
                    "id BIGINT PRIMARY KEY AUTO_INCREMENT," +
                    "reservation_id BIGINT NOT NULL UNIQUE," +
                    "amount_cents INT NOT NULL," +
                    "paid_at VARCHAR(32) NOT NULL," +
                    "method VARCHAR(64) NOT NULL," +
                    "FOREIGN KEY(reservation_id) REFERENCES reservations(id) ON DELETE RESTRICT" +
                    ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            seedHalls(st);
        }
    }

    private void ensureMoviesColumnsSqlite(Statement st) throws SQLException {
        boolean hasPoster = false;
        try (ResultSet ti = st.executeQuery("PRAGMA table_info(movies)")) {
            while (ti.next()) {
                String name = ti.getString("name");
                if ("poster_path".equalsIgnoreCase(name)) hasPoster = true;
            }
        }
        if (!hasPoster) st.execute("ALTER TABLE movies ADD COLUMN poster_path TEXT NOT NULL DEFAULT ''");
    }

    private void ensureMoviesColumnsMySql() throws SQLException {
        ensureColumnMySql("movies", "poster_path",
                "ALTER TABLE movies ADD COLUMN poster_path VARCHAR(512) NOT NULL DEFAULT ''");
    }

    private void ensureUsersColumnsSqlite(Statement st) throws SQLException {
        boolean hasBanned = false;
        boolean hasDisplay = false;
        boolean hasAvatar = false;
        boolean hasContact = false;
        boolean hasLastName = false;
        boolean hasFirstName = false;
        boolean hasCity = false;
        boolean hasActive = false;

        try (ResultSet ti = st.executeQuery("PRAGMA table_info(users)")) {
            while (ti.next()) {
                String name = ti.getString("name");
                if ("is_banned".equalsIgnoreCase(name)) hasBanned = true;
                if ("display_name".equalsIgnoreCase(name)) hasDisplay = true;
                if ("avatar_base64".equalsIgnoreCase(name)) hasAvatar = true;
                if ("contact".equalsIgnoreCase(name)) hasContact = true;
                if ("last_name".equalsIgnoreCase(name)) hasLastName = true;
                if ("first_name".equalsIgnoreCase(name)) hasFirstName = true;
                if ("city".equalsIgnoreCase(name)) hasCity = true;
                if ("is_active".equalsIgnoreCase(name)) hasActive = true;
            }
        }

        if (!hasBanned) st.execute("ALTER TABLE users ADD COLUMN is_banned INTEGER NOT NULL DEFAULT 0");
        if (!hasDisplay) st.execute("ALTER TABLE users ADD COLUMN display_name TEXT NOT NULL DEFAULT ''");
        if (!hasAvatar) st.execute("ALTER TABLE users ADD COLUMN avatar_base64 TEXT NOT NULL DEFAULT ''");
        if (!hasContact) st.execute("ALTER TABLE users ADD COLUMN contact TEXT NOT NULL DEFAULT ''");
        if (!hasLastName) st.execute("ALTER TABLE users ADD COLUMN last_name TEXT NOT NULL DEFAULT ''");
        if (!hasFirstName) st.execute("ALTER TABLE users ADD COLUMN first_name TEXT NOT NULL DEFAULT ''");
        if (!hasCity) st.execute("ALTER TABLE users ADD COLUMN city TEXT NOT NULL DEFAULT ''");
        if (!hasActive) st.execute("ALTER TABLE users ADD COLUMN is_active INTEGER NOT NULL DEFAULT 1");
    }

    private void ensureUsersColumnsMySql() throws SQLException {
        ensureColumnMySql("users", "is_banned",
                "ALTER TABLE users ADD COLUMN is_banned TINYINT(1) NOT NULL DEFAULT 0");
        ensureColumnMySql("users", "display_name",
                "ALTER TABLE users ADD COLUMN display_name VARCHAR(255) NOT NULL DEFAULT ''");
        ensureColumnMySql("users", "avatar_base64",
                "ALTER TABLE users ADD COLUMN avatar_base64 LONGTEXT NOT NULL");
        ensureColumnMySql("users", "contact",
                "ALTER TABLE users ADD COLUMN contact VARCHAR(255) NOT NULL DEFAULT ''");
        ensureColumnMySql("users", "last_name",
                "ALTER TABLE users ADD COLUMN last_name VARCHAR(255) NOT NULL DEFAULT ''");
        ensureColumnMySql("users", "first_name",
                "ALTER TABLE users ADD COLUMN first_name VARCHAR(255) NOT NULL DEFAULT ''");
        ensureColumnMySql("users", "city",
                "ALTER TABLE users ADD COLUMN city VARCHAR(255) NOT NULL DEFAULT ''");
        ensureColumnMySql("users", "is_active",
                "ALTER TABLE users ADD COLUMN is_active TINYINT(1) NOT NULL DEFAULT 1");
    }

    private void ensureColumnMySql(String tableName, String columnName, String alterSql) throws SQLException {
        String sql =
                "SELECT COUNT(*) FROM INFORMATION_SCHEMA.COLUMNS " +
                        "WHERE TABLE_SCHEMA = DATABASE() AND TABLE_NAME = ? AND COLUMN_NAME = ?";

        try (PreparedStatement ps = connection.prepareStatement(sql)) {
            ps.setString(1, tableName);
            ps.setString(2, columnName);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (Statement stmt = connection.createStatement()) {
                        stmt.execute(alterSql);
                    }
                }
            }
        }
    }

    private void seedHalls(Statement st) throws SQLException {
        if (isMySql()) {
            st.execute("INSERT IGNORE INTO halls(name, `rows`, `cols`) VALUES ('Hall A', 9, 16)");
            st.execute("INSERT IGNORE INTO halls(name, `rows`, `cols`) VALUES ('Hall B', 8, 14)");
        } else {
            st.execute("INSERT OR IGNORE INTO halls(name, rows, cols) VALUES ('Hall A', 9, 16)");
            st.execute("INSERT OR IGNORE INTO halls(name, rows, cols) VALUES ('Hall B', 8, 14)");
        }
    }

    public void seedAdminIfNeeded(String username, String password) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT id FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        insertUser(username, password, UserRole.ADMIN);
        System.out.println("Seeded admin user: " + username + " / " + password);
        createUserIfMissing("staff", "staff123", UserRole.STAFF);
        createUserIfMissing("guest", "guest", UserRole.GUEST);
        seedDemoContent();
    }

    private void createUserIfMissing(String username, String password, UserRole role) {
        try (PreparedStatement ps = connection.prepareStatement("SELECT id FROM users WHERE username=?")) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return;
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }

        insertUser(username, password, role);
    }

    private void insertUser(String username, String password, UserRole role) {
        String salt = Passwords.randomSalt();
        String hash = Passwords.hash(password, salt);

        try (PreparedStatement ps = connection.prepareStatement(
                "INSERT INTO users(username, salt, password_hash, role, is_banned, display_name, avatar_base64, contact, last_name, first_name, city, is_active) VALUES (?,?,?,?,0,'','','','','','',1)")) {
            ps.setString(1, username);
            ps.setString(2, salt);
            ps.setString(3, hash);
            ps.setString(4, role.name());
            ps.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Insert user failed: " + e.getMessage(), e);
        }
    }

    private void seedDemoContent() {
        try (Statement st = connection.createStatement()) {
            ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM movies");
            int mCount = rs.next() ? rs.getInt(1) : 0;

            if (mCount < 8) {
                st.execute("DELETE FROM sessions");
                st.execute("DELETE FROM movies");
                st.execute("INSERT INTO movies(title, duration_min, rating, description, poster_path) VALUES " +
                        "('Крик 7', 120, '18+', 'Триллер с элементами детектива.', '')," +
                        "('К себе нежно', 115, '12+', 'Теплая история о принятии себя.', '')," +
                        "('Царевна-лягушка 2', 105, '6+', 'Семейное фэнтези-приключение.', '')," +
                        "('Ограбление в Лос-Анджелесе', 140, '16+', 'Криминальный триллер о большом деле.', '')," +
                        "('Драники', 90, '6+', 'Легкая семейная комедия.', '')," +
                        "('Дюна: Часть вторая', 166, '12+', 'Научно-фантастический эпос.', '')," +
                        "('Город теней', 125, '16+', 'Мрачный нуар в большом городе.', '')," +
                        "('Полет на Марс', 118, '12+', 'Фантастика о миссии, которая пошла не по плану.', '')," +
                        "('Снежный экспресс', 100, '6+', 'Приключения в зимнем путешествии.', '')," +
                        "('Код: Ночь', 130, '18+', 'Детективная история с неожиданными поворотами.', '')," +
                        "('Комната смеха', 85, '12+', 'Комедия про странный квест-рум.', '')," +
                        "('Легенда о воде', 110, '6+', 'Сказка о дружбе и природе.', '')," +
                        "('Вторая смена', 112, '16+', 'Драма о выборе и последствиях.', '')," +
                        "('Пиксели 3', 80, '6+', 'Анимационное приключение для всей семьи.', '')," +
                        "('Ночной рейс', 123, '18+', 'Экшен в замкнутом пространстве.', '' )");
            }

            rs = st.executeQuery("SELECT COUNT(*) FROM sessions");
            int sCount = rs.next() ? rs.getInt(1) : 0;

            if (sCount < 10) {
                st.execute("DELETE FROM sessions");
                LocalDateTime now = LocalDateTime.now();
                int[] basePrices = new int[]{1600, 1650, 2400, 1500, 1200, 1800, 1400, 1300, 1100, 2000, 1250, 1350, 1450, 1000, 2100};

                for (int movieId = 1; movieId <= 15; movieId++) {
                    for (int day = 0; day < 3; day++) {
                        LocalDateTime d = now.plusDays(day).withSecond(0).withNano(0);
                        LocalDateTime t1 = d.withHour(14).withMinute(30);
                        LocalDateTime t2 = d.withHour(16).withMinute(0);
                        LocalDateTime t3 = d.withHour(19).withMinute(0);

                        int hallId = (movieId % 2 == 0) ? 2 : 1;
                        int price = basePrices[movieId - 1];

                        st.execute("INSERT INTO sessions(movie_id, hall_id, start_time, base_price_cents) VALUES (" + movieId + ", " + hallId + ", '" + t1.toString() + "', " + price + ")");
                        st.execute("INSERT INTO sessions(movie_id, hall_id, start_time, base_price_cents) VALUES (" + movieId + ", " + hallId + ", '" + t2.toString() + "', " + price + ")");
                        st.execute("INSERT INTO sessions(movie_id, hall_id, start_time, base_price_cents) VALUES (" + movieId + ", " + hallId + ", '" + t3.toString() + "', " + price + ")");
                    }
                }
            }
        } catch (SQLException e) {
            // demo seed: ignore
        }
    }

    public void close() {
        try { if (connection != null) connection.close(); } catch (SQLException ignored) {}
    }
}
