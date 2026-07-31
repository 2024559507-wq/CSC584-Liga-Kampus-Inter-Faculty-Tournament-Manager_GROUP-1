package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getAdminFixtures")
public class GetAdminFixturesServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder("[");
        String sql = "SELECT f.ID, f.HOME_TEAM_ID, f.AWAY_TEAM_ID, t1.NAME AS HOME_TEAM, t2.NAME AS AWAY_TEAM, f.MATCH_DATE, f.MATCH_TIME, f.VENUE, f.STATUS " +
                     "FROM LIGAKAMPUS.FIXTURES f " +
                     "JOIN LIGAKAMPUS.TEAMS t1 ON f.HOME_TEAM_ID = t1.ID " +
                     "JOIN LIGAKAMPUS.TEAMS t2 ON f.AWAY_TEAM_ID = t2.ID";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("ID")).append(",")
                    .append("\"homeTeamId\":").append(rs.getInt("HOME_TEAM_ID")).append(",")
                    .append("\"awayTeamId\":").append(rs.getInt("AWAY_TEAM_ID")).append(",")
                    .append("\"homeTeam\":\"").append(escapeJson(rs.getString("HOME_TEAM"))).append("\",")
                    .append("\"awayTeam\":\"").append(escapeJson(rs.getString("AWAY_TEAM"))).append("\",")
                    .append("\"matchDate\":\"").append(rs.getString("MATCH_DATE")).append(" ").append(rs.getString("MATCH_TIME")).append("\",")
                    .append("\"venue\":\"").append(escapeJson(rs.getString("VENUE"))).append("\",")
                    .append("\"status\":\"").append(escapeJson(rs.getString("STATUS"))).append("\"")
                    .append("}");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");
        out.print(json.toString());
        out.flush();
    }

    private String escapeJson(String str) {
        if (str == null) return "";
        return str.replace("\"", "\\\"");
    }
}