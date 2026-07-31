package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/updateFixtureStatus")
public class UpdateFixtureStatusServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        try {
            int fixtureId = Integer.parseInt(request.getParameter("fixture_id"));
            int homeScore = Integer.parseInt(request.getParameter("home_score"));
            int awayScore = Integer.parseInt(request.getParameter("away_score"));
            
            // Ambil array ID pemain penjaring dari borang HTML
            String[] scorerPlayerIds = request.getParameterValues("scorer_player_id");

            String status = "Completed (" + homeScore + " - " + awayScore + ")";

            try (Connection conn = DBConnection.getConnection()) {
                
                // 1. Dapatkan nama-nama pemain berdasarkan ID yang dipilih untuk dijadikan string
                StringBuilder scorersBuilder = new StringBuilder();
                if (scorerPlayerIds != null) {
                    for (String playerIdStr : scorerPlayerIds) {
                        if (playerIdStr != null && !playerIdStr.trim().isEmpty()) {
                            int playerId = Integer.parseInt(playerIdStr);
                            String playerNameQuery = "SELECT NAME FROM LIGAKAMPUS.PLAYERS WHERE ID = ?";
                            try (PreparedStatement pstmtPlayer = conn.prepareStatement(playerNameQuery)) {
                                pstmtPlayer.setInt(1, playerId);
                                try (ResultSet rsPlayer = pstmtPlayer.executeQuery()) {
                                    if (rsPlayer.next()) {
                                        String pName = rsPlayer.getString("NAME");
                                        if (scorersBuilder.length() > 0) {
                                            scorersBuilder.append(", ");
                                        }
                                        scorersBuilder.append(pName);
                                    }
                                }
                            }
                        }
                    }
                }
                String scorersText = scorersBuilder.toString();

                // 2. Kemaskini status di dalam jadual FIXTURES
                String updateFixtureSql = "UPDATE LIGAKAMPUS.FIXTURES SET STATUS = ? WHERE ID = ?";
                try (PreparedStatement pstmt1 = conn.prepareStatement(updateFixtureSql)) {
                    pstmt1.setString(1, status);
                    pstmt1.setInt(2, fixtureId);
                    pstmt1.executeUpdate();
                }

                // 3. Semak sama ada rekod dalam jadual RESULTS sudah wujud untuk fixture ini
                boolean resultExists = false;
                String checkResultSql = "SELECT COUNT(*) FROM LIGAKAMPUS.RESULTS WHERE FIXTURE_ID = ?";
                try (PreparedStatement pstmtCheck = conn.prepareStatement(checkResultSql)) {
                    pstmtCheck.setInt(1, fixtureId);
                    try (ResultSet rs = pstmtCheck.executeQuery()) {
                        if (rs.next() && rs.getInt(1) > 0) {
                            resultExists = true;
                        }
                    }
                }

                // 4. Masukkan atau kemaskini skor berserta lajur SCORERS ke dalam jadual RESULTS
                if (resultExists) {
                    String updateResultSql = "UPDATE LIGAKAMPUS.RESULTS SET HOME_SCORE = ?, AWAY_SCORE = ?, SCORERS = ? WHERE FIXTURE_ID = ?";
                    try (PreparedStatement pstmtUpdateRes = conn.prepareStatement(updateResultSql)) {
                        pstmtUpdateRes.setInt(1, homeScore);
                        pstmtUpdateRes.setInt(2, awayScore);
                        pstmtUpdateRes.setString(3, scorersText.isEmpty() ? null : scorersText);
                        pstmtUpdateRes.setInt(4, fixtureId);
                        pstmtUpdateRes.executeUpdate();
                    }
                } else {
                    String insertResultSql = "INSERT INTO LIGAKAMPUS.RESULTS (FIXTURE_ID, HOME_SCORE, AWAY_SCORE, SCORERS) VALUES (?, ?, ?, ?)";
                    try (PreparedStatement pstmtInsertRes = conn.prepareStatement(insertResultSql)) {
                        pstmtInsertRes.setInt(1, fixtureId);
                        pstmtInsertRes.setInt(2, homeScore);
                        pstmtInsertRes.setInt(3, awayScore);
                        pstmtInsertRes.setString(4, scorersText.isEmpty() ? null : scorersText);
                        pstmtInsertRes.executeUpdate();
                    }
                }

                response.sendRedirect("fixtures.html?status=updatesuccess");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("fixtures.html?status=error");
        }
    }
}