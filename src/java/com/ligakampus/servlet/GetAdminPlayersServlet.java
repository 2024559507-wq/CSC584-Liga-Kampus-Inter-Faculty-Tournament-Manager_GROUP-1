package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getAdminPlayers")
public class GetAdminPlayersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        StringBuilder jsonBuilder = new StringBuilder();
        jsonBuilder.append("[");

        // Query menyambungkan jadual PLAYERS dan TEAMS mengikut struktur database anda
        String sql = "SELECT p.ID, p.NAME AS PLAYER_NAME, t.NAME AS TEAM_NAME, " +
                     "p.POSITION, p.JERSEY_NUMBER " +
                     "FROM PLAYERS p JOIN TEAMS t ON p.TEAM_ID = t.ID";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    jsonBuilder.append(",");
                }
                first = false;

                jsonBuilder.append("{");
                jsonBuilder.append("\"id\":").append(rs.getInt("ID")).append(",");
                jsonBuilder.append("\"playerName\":\"").append(escapeJson(rs.getString("PLAYER_NAME"))).append("\",");
                jsonBuilder.append("\"teamName\":\"").append(escapeJson(rs.getString("TEAM_NAME"))).append("\",");
                jsonBuilder.append("\"position\":\"").append(escapeJson(rs.getString("POSITION"))).append("\",");
                jsonBuilder.append("\"jerseyNumber\":").append(rs.getInt("JERSEY_NUMBER"));
                jsonBuilder.append("}");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        jsonBuilder.append("]");
        out.print(jsonBuilder.toString());
        out.flush();
    }

    private String escapeJson(String val) {
        if (val == null) return "";
        return val.replace("\"", "\\\"").replace("\n", " ").replace("\r", " ");
    }
}