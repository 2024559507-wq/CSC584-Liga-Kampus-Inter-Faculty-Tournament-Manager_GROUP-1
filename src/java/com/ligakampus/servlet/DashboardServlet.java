package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getDashboardStats")
public class DashboardServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        int totalTeams = 0;
        int totalMatches = 0;
        int completedMatches = 0;

        try (Connection conn = DBConnection.getConnection()) {
            // 1. Kira jumlah pasukan
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM LIGAKAMPUS.TEAMS")) {
                if (rs.next()) {
                    totalTeams = rs.getInt(1);
                }
            }

            // 2. Kira jumlah perlawanan & perlawanan selesai
            try (Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery("SELECT STATUS FROM LIGAKAMPUS.FIXTURES")) {
                while (rs.next()) {
                    totalMatches++;
                    String status = rs.getString(1);
                    if (status != null && status.startsWith("Completed")) {
                        completedMatches++;
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Bina JSON secara manual untuk mengelakkan ralat perpustakaan luar
        PrintWriter out = response.getWriter();
        out.print("{\n");
        out.print("  \"totalTeams\": " + totalTeams + ",\n");
        out.print("  \"totalMatches\": " + totalMatches + ",\n");
        out.print("  \"completedMatches\": " + completedMatches + "\n");
        out.print("}");
        out.flush();
    }
}