package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/addFixture")
public class AddFixtureServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        request.setCharacterEncoding("UTF-8");
        
        try {
            int homeTeamId = Integer.parseInt(request.getParameter("home_team_id"));
            int awayTeamId = Integer.parseInt(request.getParameter("away_team_id"));
            String matchDate = request.getParameter("match_date");
            String matchTime = request.getParameter("match_time");
            String venue = request.getParameter("venue");
            String status = "Scheduled";

            String sql = "INSERT INTO LIGAKAMPUS.FIXTURES (HOME_TEAM_ID, AWAY_TEAM_ID, MATCH_DATE, MATCH_TIME, VENUE, STATUS) VALUES (?, ?, ?, ?, ?, ?)";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, homeTeamId);
                pstmt.setInt(2, awayTeamId);
                pstmt.setString(3, matchDate);
                pstmt.setString(4, matchTime);
                pstmt.setString(5, venue);
                pstmt.setString(6, status);

                pstmt.executeUpdate();
                response.sendRedirect("fixtures.html?status=success");

            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("fixtures.html?status=error");
        }
    }
}