package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/addTeam")
public class AddTeamServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String teamName = request.getParameter("team_name");
        String faculty = request.getParameter("faculty");
        String managerName = request.getParameter("manager_name");

        try (Connection conn = DBConnection.getConnection()) {
            // Match your database table column: 'NAME' instead of 'TEAM_NAME'
            String sql = "INSERT INTO teams (NAME, FACULTY, MANAGER_NAME) VALUES (?, ?, ?)";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, teamName);
            stmt.setString(2, faculty);
            stmt.setString(3, managerName);

            stmt.executeUpdate();

            // Success redirect
            response.sendRedirect("teams.html?status=success");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("teams.html?status=error");
        }
    }
}