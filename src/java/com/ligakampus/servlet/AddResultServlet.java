package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/updateResult")
public class AddResultServlet extends HttpServlet {
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        try {
            int fixtureId = Integer.parseInt(request.getParameter("fixture_id"));
            int homeScore = Integer.parseInt(request.getParameter("home_score"));
            int awayScore = Integer.parseInt(request.getParameter("away_score"));

            String sql = "UPDATE FIXTURES SET HOME_SCORE = ?, AWAY_SCORE = ?, STATUS = 'Completed' WHERE ID = ?";

            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement pstmt = conn.prepareStatement(sql)) {

                pstmt.setInt(1, homeScore);
                pstmt.setInt(2, awayScore);
                pstmt.setInt(3, fixtureId);

                pstmt.executeUpdate();
                response.sendRedirect("results.html?status=success");
            }
        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("results.html?status=error");
        }
    }
}