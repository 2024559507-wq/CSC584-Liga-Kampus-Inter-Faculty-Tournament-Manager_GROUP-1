package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/registerTeamPlayers")
public class RegisterTeamPlayersServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String teamName = request.getParameter("team_name");
        String faculty = request.getParameter("faculty");
        String managerName = request.getParameter("manager_name");

        String[] playerNames = request.getParameterValues("player_names[]");
        String[] playerPositions = request.getParameterValues("player_positions[]");
        String[] playerJerseys = request.getParameterValues("player_jerseys[]");

        Connection conn = null;
        try {
            conn = DBConnection.getConnection();
            conn.setAutoCommit(false); 

            // Simpan ke jadual TEAMS
            String teamSql = "INSERT INTO TEAMS (NAME, FACULTY, MANAGER_NAME) VALUES (?, ?, ?)";
            PreparedStatement teamStmt = conn.prepareStatement(teamSql, Statement.RETURN_GENERATED_KEYS);
            teamStmt.setString(1, teamName);
            teamStmt.setString(2, faculty);
            teamStmt.setString(3, managerName);
            teamStmt.executeUpdate();

            ResultSet generatedKeys = teamStmt.getGeneratedKeys();
            int teamId = 0;
            if (generatedKeys.next()) {
                teamId = generatedKeys.getInt(1);
            }

            // Simpan ke jadual PLAYERS menggunakan kolum JERSEY_NUMBER
            if (playerNames != null && teamId > 0) {
                String playerSql = "INSERT INTO PLAYERS (TEAM_ID, NAME, POSITION, JERSEY_NUMBER) VALUES (?, ?, ?, ?)";
                PreparedStatement playerStmt = conn.prepareStatement(playerSql);

                for (int i = 0; i < playerNames.length; i++) {
                    playerStmt.setInt(1, teamId);
                    playerStmt.setString(2, playerNames[i]);
                    playerStmt.setString(3, playerPositions[i]);
                    playerStmt.setInt(4, Integer.parseInt(playerJerseys[i]));
                    playerStmt.addBatch();
                }
                playerStmt.executeBatch();
            }

            conn.commit();
            response.sendRedirect("manager_dashboard.html?status=success");

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
            e.printStackTrace();
            response.sendRedirect("manager_dashboard.html?status=error");
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException ex) { ex.printStackTrace(); }
            }
        }
    }
}