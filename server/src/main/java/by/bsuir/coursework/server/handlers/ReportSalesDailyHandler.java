package by.bsuir.coursework.server.handlers;

import by.bsuir.coursework.common.Request;
import by.bsuir.coursework.common.Response;
import by.bsuir.coursework.common.UserRole;
import by.bsuir.coursework.server.core.AuthException;
import by.bsuir.coursework.server.db.Database;
import by.bsuir.coursework.server.security.SessionManager;
import by.bsuir.coursework.common.SalesRowDto;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

public class ReportSalesDailyHandler extends AbstractHandler {
    @Override
    public Response handle(Request req, Database db, SessionManager sessions) throws Exception {
        SessionManager.Principal p = requireAuth(req, sessions);
        if (p.role == UserRole.GUEST) throw new AuthException("Отчеты доступны сотруднику/админу");

        List<SalesRowDto> rows = new ArrayList<SalesRowDto>();
        String dayExpr = db.isMySql() ? "SUBSTRING(p.paid_at,1,10)" : "substr(p.paid_at,1,10)";
        String sql = "SELECT " + dayExpr + " as day, " +
                "COALESCE(SUM((SELECT COUNT(*) FROM reserved_seats rs WHERE rs.reservation_id = r.id)), 0) as tickets, " +
                "COALESCE(SUM(p.amount_cents), 0) as revenue " +
                "FROM payments p " +
                "JOIN reservations r ON r.id=p.reservation_id " +
                "WHERE r.status='PAID' " +
                "GROUP BY day ORDER BY day DESC LIMIT 30";
        try (PreparedStatement ps = db.c().prepareStatement(sql)) {
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                rows.add(new SalesRowDto(rs.getString("day"), rs.getInt("tickets"), rs.getInt("revenue")));
            }
        }
        return Response.ok().put("rows", rows);
    }
}
