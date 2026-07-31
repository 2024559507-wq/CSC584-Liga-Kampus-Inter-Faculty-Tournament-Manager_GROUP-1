package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/teams")
public class TeamServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        List<Map<String, Object>> teamList = new ArrayList<>();
        
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT * FROM teams ORDER BY id DESC")) {
            
            while (rs.next()) {
                Map<String, Object> team = new HashMap<>();
                team.put("id", rs.getInt("id"));
                team.put("teamName", rs.getString("team_name"));
                team.put("faculty", rs.getString("faculty"));
                team.put("managerName", rs.getString("manager_name"));
                teamList.add(team);
            }
        } catch (Exception e) {
            throw new ServletException("Error loading teams", e);
        }

        request.setAttribute("teams", teamList);
        request.getRequestDispatcher("teams.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        String action = request.getParameter("action");

        try (Connection conn = DBConnection.getConnection()) {
            if ("add".equals(action)) {
                String teamName = request.getParameter("team_name");
                String faculty = request.getParameter("faculty");
                String managerName = request.getParameter("manager_name");

                String sql = "INSERT INTO teams (team_name, faculty, manager_name) VALUES (?, ?, ?)";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, teamName);
                stmt.setString(2, faculty);
                stmt.setString(3, managerName);
                stmt.executeUpdate();
            } else if ("delete".equals(action)) {
                int teamId = Integer.parseInt(request.getParameter("team_id"));
                String sql = "DELETE FROM teams WHERE id = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setInt(1, teamId);
                stmt.executeUpdate();
            }
        } catch (Exception e) {
            throw new ServletException("Error modifying team data", e);
        }

        response.sendRedirect("teams");
    }
}