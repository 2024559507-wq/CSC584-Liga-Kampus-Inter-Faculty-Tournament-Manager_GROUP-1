package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;

@WebServlet("/editTeam")
public class EditTeamServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        int id = Integer.parseInt(request.getParameter("id"));
        String teamName = request.getParameter("team_name");
        String faculty = request.getParameter("faculty");
        String managerName = request.getParameter("manager_name");

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "UPDATE TEAMS SET NAME = ?, FACULTY = ?, MANAGER_NAME = ? WHERE ID = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, teamName);
            stmt.setString(2, faculty);
            stmt.setString(3, managerName);
            stmt.setInt(4, id);

            stmt.executeUpdate();

            response.sendRedirect("teams.html?status=updated");

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("teams.html?status=error");
        }
    }
}