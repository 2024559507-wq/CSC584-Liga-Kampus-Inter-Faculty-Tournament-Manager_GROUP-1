package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getAdminResults")
public class GetAdminResultsServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder("[");
        String sql = "SELECT f.ID, t1.NAME AS HOME_TEAM, t2.NAME AS AWAY_TEAM, f.HOME_SCORE, f.AWAY_SCORE, f.MATCH_DATE " +
                     "FROM FIXTURES f " +
                     "JOIN TEAMS t1 ON f.HOME_TEAM_ID = t1.ID " +
                     "JOIN TEAMS t2 ON f.AWAY_TEAM_ID = t2.ID " +
                     "WHERE f.STATUS = 'Completed' " +
                     "ORDER BY f.MATCH_DATE DESC";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean first = true;
            while (rs.next()) {
                if (!first) json.append(",");
                first = false;

                json.append("{")
                    .append("\"id\":").append(rs.getInt("ID")).append(",")
                    .append("\"homeTeam\":\"").append(rs.getString("HOME_TEAM").replace("\"", "\\\"")).append("\",")
                    .append("\"awayTeam\":\"").append(rs.getString("AWAY_TEAM").replace("\"", "\\\"")).append("\",")
                    .append("\"homeScore\":").append(rs.getInt("HOME_SCORE")).append(",")
                    .append("\"awayScore\":").append(rs.getInt("AWAY_SCORE")).append(",")
                    .append("\"matchDate\":\"").append(rs.getString("MATCH_DATE")).append("\"")
                    .append("}");
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");
        out.print(json.toString());
        out.flush();
    }
}