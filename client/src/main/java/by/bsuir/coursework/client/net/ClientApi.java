package by.bsuir.coursework.client.net;

import by.bsuir.coursework.common.*;
import by.bsuir.coursework.common.dto.MovieDto;
import by.bsuir.coursework.common.dto.ReservationDto;
import by.bsuir.coursework.common.SalesRowDto;
import by.bsuir.coursework.common.dto.SeatDto;
import by.bsuir.coursework.common.dto.SessionDto;
import by.bsuir.coursework.common.dto.UserDto;
import by.bsuir.coursework.common.dto.UserProfileDto;

import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.Socket;
import java.util.List;
import java.util.Set;


public class ClientApi {

    private final String host;
    private final int port;

    private Socket socket;
    private ObjectOutputStream out;
    private ObjectInputStream in;

    private String token;
    private UserRole role;
    private String username;

    public ClientApi(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public synchronized void connect() throws Exception {
        if (socket != null && socket.isConnected()) return;
        socket = new Socket(host, port);
        out = new ObjectOutputStream(socket.getOutputStream());
        in = new ObjectInputStream(socket.getInputStream());
    }

    public synchronized void close() {
        try { if (socket != null) socket.close(); } catch (Exception ignored) {}
        socket = null; out = null; in = null;
        token = null; role = null; username = null;
    }

    private synchronized Response call(Request req) throws Exception {
        connect();
        out.writeObject(req);
        out.flush();
        Object obj = in.readObject();
        return (Response) obj;
    }

    public boolean login(String username, String password) throws Exception {
        Response r = call(new Request(CommandType.LOGIN, null).put("username", username).put("password", password));
        if (!r.isOk()) return false;
        this.token = (String) r.getData().get("token");
        this.role = (UserRole) r.getData().get("role");
        this.username = (String) r.getData().get("username");
        return true;
    }


    public void register(String username, String password) throws Exception {
        Response r = call(new Request(CommandType.REGISTER, null)
                .put("username", username)
                .put("password", password));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void logout() throws Exception {
        call(new Request(CommandType.LOGOUT, token));
        close();
    }

    public UserRole getRole() { return role; }
    public String getUsername() { return username; }

    @SuppressWarnings("unchecked")
    public List<MovieDto> listMovies() throws Exception {
        Response r = call(new Request(CommandType.LIST_MOVIES, token));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<MovieDto>) r.getData().get("movies");
    }

    @SuppressWarnings("unchecked")
    public List<MovieDto> searchMovies(String query) throws Exception {
        Response r = call(new Request(CommandType.SEARCH_MOVIES, token).put("query", query));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<MovieDto>) r.getData().get("movies");
    }

    public MovieDto movieDetails(long movieId) throws Exception {
        Response r = call(new Request(CommandType.MOVIE_DETAILS, token).put("movieId", movieId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (MovieDto) r.getData().get("movie");
    }

    @SuppressWarnings("unchecked")
    public List<SessionDto> listSessions(Long movieId) throws Exception {
        Request req = new Request(CommandType.LIST_SESSIONS, token);
        if (movieId != null) req.put("movieId", movieId);
        Response r = call(req);
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<SessionDto>) r.getData().get("sessions");
    }

    @SuppressWarnings("unchecked")
    public Seatmap seatmap(long sessionId) throws Exception {
        Response r = call(new Request(CommandType.SESSION_SEATMAP, token).put("sessionId", sessionId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        int rows = (Integer) r.getData().get("rows");
        int cols = (Integer) r.getData().get("cols");
        Set<String> taken = (Set<String>) r.getData().get("taken");
        return new Seatmap(rows, cols, taken);
    }

    public ReservationResult createReservation(long sessionId, List<SeatDto> seats) throws Exception {
        Response r = call(new Request(CommandType.CREATE_RESERVATION, token).put("sessionId", sessionId).put("seats", seats));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        long reservationId = (Long) r.getData().get("reservationId");
        int total = (Integer) r.getData().get("totalCents");
        return new ReservationResult(reservationId, total);
    }

    public void cancelReservation(long reservationId) throws Exception {
        Response r = call(new Request(CommandType.CANCEL_RESERVATION, token).put("reservationId", reservationId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void payReservation(long reservationId, String method) throws Exception {
        Response r = call(new Request(CommandType.PAY_RESERVATION, token).put("reservationId", reservationId).put("method", method));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void refundReservation(long reservationId) throws Exception {
        Response r = call(new Request(CommandType.REFUND_RESERVATION, token).put("reservationId", reservationId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    @SuppressWarnings("unchecked")
    public List<ReservationDto> myReservations() throws Exception {
        Response r = call(new Request(CommandType.MY_RESERVATIONS, token));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<ReservationDto>) r.getData().get("reservations");
    }

    @SuppressWarnings("unchecked")
    public List<SalesRowDto> reportSalesDaily() throws Exception {
        Response r = call(new Request(CommandType.REPORT_SALES_DAILY, token));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<SalesRowDto>) r.getData().get("rows");
    }

    public void adminCreateMovie(String title, int durationMin, String rating, String description, String posterPath) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_CREATE_MOVIE, token)
                .put("title", title).put("durationMin", durationMin).put("rating", rating).put("description", description).put("posterPath", posterPath));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }


    public void adminUpdateMovie(long movieId, String title, int durationMin, String rating, String description, String posterPath) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_UPDATE_MOVIE, token)
                .put("movieId", movieId).put("title", title).put("durationMin", durationMin).put("rating", rating)
                .put("description", description).put("posterPath", posterPath));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void adminDeleteMovie(long movieId) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_DELETE_MOVIE, token).put("movieId", movieId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void adminCreateUser(String username, String password, UserRole role,
                                String contact, String lastName, String firstName,
                                String city, boolean active) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_CREATE_USER, token)
                .put("username", username)
                .put("password", password)
                .put("role", role)
                .put("contact", contact)
                .put("lastName", lastName)
                .put("firstName", firstName)
                .put("city", city)
                .put("active", active));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void adminCreateSession(long movieId, long hallId, String startTimeIso, int basePriceCents) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_CREATE_SESSION, token)
                .put("movieId", movieId).put("hallId", hallId).put("startTimeIso", startTimeIso).put("basePriceCents", basePriceCents));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    @SuppressWarnings("unchecked")
    public List<SessionDto> adminListSessions(Long movieId) throws Exception {
        Request req = new Request(CommandType.ADMIN_LIST_SESSIONS, token);
        if (movieId != null) req.put("movieId", movieId);
        Response r = call(req);
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<SessionDto>) r.getData().get("sessions");
    }

    public void adminUpdateSession(long sessionId, long movieId, long hallId, String startTimeIso, int basePriceCents) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_UPDATE_SESSION, token)
                .put("sessionId", sessionId)
                .put("movieId", movieId)
                .put("hallId", hallId)
                .put("startTimeIso", startTimeIso)
                .put("basePriceCents", basePriceCents));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void adminDeleteSession(long sessionId) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_DELETE_SESSION, token).put("sessionId", sessionId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }


    public static class Seatmap {
        public final int rows;
        public final int cols;
        public final Set<String> taken;
        public Seatmap(int rows, int cols, Set<String> taken) { this.rows = rows; this.cols = cols; this.taken = taken; }
    }

    public static class ReservationResult {
        public final long reservationId;
        public final int totalCents;
        public ReservationResult(long reservationId, int totalCents) { this.reservationId = reservationId; this.totalCents = totalCents; }
    }



    @SuppressWarnings("unchecked")
    public List<UserDto> adminListUsers() throws Exception {
        Response r = call(new Request(CommandType.ADMIN_LIST_USERS, token));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<UserDto>) r.getData().get("users");
    }

    public void adminSetUserBanned(long userId, boolean banned) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_SET_USER_BANNED, token)
                .put("userId", userId)
                .put("banned", banned));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    @SuppressWarnings("unchecked")
    public List<ReservationDto> adminUserReservations(long userId) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_USER_RESERVATIONS, token).put("userId", userId));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (List<ReservationDto>) r.getData().get("reservations");
    }

    public void adminSetReservationStatus(long reservationId, String status) throws Exception {
        Response r = call(new Request(CommandType.ADMIN_SET_RESERVATION_STATUS, token)
                .put("reservationId", reservationId)
                .put("status", status));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }



    public UserProfileDto profileGet() throws Exception {
        Response r = call(new Request(CommandType.PROFILE_GET, token));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
        return (UserProfileDto) r.getData().get("profile");
    }

    public void profileUpdate(String displayName) throws Exception {
        Response r = call(new Request(CommandType.PROFILE_UPDATE, token).put("displayName", displayName));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void profileUpdateAvatar(String avatarBase64) throws Exception {
        Response r = call(new Request(CommandType.PROFILE_UPDATE_AVATAR, token).put("avatarBase64", avatarBase64));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }

    public void profileChangePassword(String oldPassword, String newPassword) throws Exception {
        Response r = call(new Request(CommandType.PROFILE_CHANGE_PASSWORD, token)
                .put("oldPassword", oldPassword)
                .put("newPassword", newPassword));
        if (!r.isOk()) throw new RuntimeException(r.getMessage());
    }
}
