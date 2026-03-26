package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.CommandType;
import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;

import java.util.EnumMap;
import java.util.Map;


public class CommandDispatcher {

    private final Database db;
    private final SessionManager sessions;
    private final Map<CommandType, CommandHandler> handlers = new EnumMap<CommandType, CommandHandler>(CommandType.class);

    public CommandDispatcher(Database db, SessionManager sessions) {
        this.db = db;
        this.sessions = sessions;


        register(new PingHandler());
        register(new LoginHandler());
        register(new RegisterHandler());
        register(new LogoutHandler());

        register(new ListMoviesHandler());
        register(new MovieDetailsHandler());
        register(new SearchMoviesHandler());

        register(new ListSessionsHandler());
        register(new SessionSeatmapHandler());

        register(new CreateReservationHandler());
        register(new CancelReservationHandler());
        register(new PayReservationHandler());
        register(new RefundReservationHandler());
        register(new MyReservationsHandler());

        register(new ReportSalesDailyHandler());

        register(new AdminCreateMovieHandler());
        register(new AdminUpdateMovieHandler());
        register(new AdminDeleteMovieHandler());
        register(new AdminCreateSessionHandler());
        register(new AdminListSessionsHandler());
        register(new AdminUpdateSessionHandler());
        register(new AdminDeleteSessionHandler());
        register(new AdminCreateUserHandler());
        register(new AdminListUsersHandler());
        register(new AdminSetUserBannedHandler());
        register(new AdminUserReservationsHandler());
        register(new AdminSetReservationStatusHandler());
        register(new ProfileGetHandler());
        register(new ProfileUpdateHandler());
        register(new ProfileChangePasswordHandler());
        register(new ProfileUpdateAvatarHandler());
    }

    private void register(CommandHandler h) {
        handlers.put(handlerType(h), h);
    }

    private CommandType handlerType(CommandHandler h) {

        if (h instanceof PingHandler) return CommandType.PING;
        if (h instanceof LoginHandler) return CommandType.LOGIN;
        if (h instanceof RegisterHandler) return CommandType.REGISTER;
        if (h instanceof LogoutHandler) return CommandType.LOGOUT;

        if (h instanceof ListMoviesHandler) return CommandType.LIST_MOVIES;
        if (h instanceof MovieDetailsHandler) return CommandType.MOVIE_DETAILS;
        if (h instanceof SearchMoviesHandler) return CommandType.SEARCH_MOVIES;

        if (h instanceof ListSessionsHandler) return CommandType.LIST_SESSIONS;
        if (h instanceof SessionSeatmapHandler) return CommandType.SESSION_SEATMAP;

        if (h instanceof CreateReservationHandler) return CommandType.CREATE_RESERVATION;
        if (h instanceof CancelReservationHandler) return CommandType.CANCEL_RESERVATION;
        if (h instanceof PayReservationHandler) return CommandType.PAY_RESERVATION;
        if (h instanceof RefundReservationHandler) return CommandType.REFUND_RESERVATION;

        if (h instanceof MyReservationsHandler) return CommandType.MY_RESERVATIONS;

        if (h instanceof ReportSalesDailyHandler) return CommandType.REPORT_SALES_DAILY;

        if (h instanceof AdminCreateMovieHandler) return CommandType.ADMIN_CREATE_MOVIE;
        if (h instanceof AdminUpdateMovieHandler) return CommandType.ADMIN_UPDATE_MOVIE;
        if (h instanceof AdminDeleteMovieHandler) return CommandType.ADMIN_DELETE_MOVIE;
        if (h instanceof AdminCreateSessionHandler) return CommandType.ADMIN_CREATE_SESSION;
        if (h instanceof AdminListSessionsHandler) return CommandType.ADMIN_LIST_SESSIONS;
        if (h instanceof AdminUpdateSessionHandler) return CommandType.ADMIN_UPDATE_SESSION;
        if (h instanceof AdminDeleteSessionHandler) return CommandType.ADMIN_DELETE_SESSION;
        if (h instanceof AdminCreateUserHandler) return CommandType.ADMIN_CREATE_USER;
        if (h instanceof AdminListUsersHandler) return CommandType.ADMIN_LIST_USERS;
        if (h instanceof AdminSetUserBannedHandler) return CommandType.ADMIN_SET_USER_BANNED;
        if (h instanceof AdminUserReservationsHandler) return CommandType.ADMIN_USER_RESERVATIONS;
        if (h instanceof AdminSetReservationStatusHandler) return CommandType.ADMIN_SET_RESERVATION_STATUS;
        if (h instanceof ProfileGetHandler) return CommandType.PROFILE_GET;
        if (h instanceof ProfileUpdateHandler) return CommandType.PROFILE_UPDATE;
        if (h instanceof ProfileChangePasswordHandler) return CommandType.PROFILE_CHANGE_PASSWORD;
        if (h instanceof ProfileUpdateAvatarHandler) return CommandType.PROFILE_UPDATE_AVATAR;

        throw new IllegalArgumentException("Unknown handler: " + h.getClass().getName());
    }

    public Response dispatch(Request req) {
        CommandHandler h = handlers.get(req.getType());
        if (h == null) return Response.error("Unknown command: " + req.getType());
        try {
            return h.handle(req, db, sessions);
        } catch (Exception e) {
            return Response.error(e.getMessage() != null ? e.getMessage() : "Server error");
        }
    }
}
