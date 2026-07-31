package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getTeamPlayers")
public class GetTeamPlayersServlet extends HttpServlet {
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        
        String teamName = request.getParameter("teamName");
        PrintWriter out = response.getWriter();
        StringBuilder json = new StringBuilder("[");

        String sql = "SELECT p.ID, p.NAME FROM LIGAKAMPUS.PLAYERS p " +
                     "JOIN LIGAKAMPUS.TEAMS t ON p.TEAM_ID = t.ID " +
                     "WHERE t.NAME = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, teamName);
            try (ResultSet rs = pstmt.executeQuery()) {
                boolean first = true;
                while (rs.next()) {
                    if (!first) json.append(",");
                    first = false;
                    json.append("{\"id\":").append(rs.getInt("ID"))
                        .append(",\"name\":\"").append(escapeJson(rs.getString("NAME"))).append("\"}");
                }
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