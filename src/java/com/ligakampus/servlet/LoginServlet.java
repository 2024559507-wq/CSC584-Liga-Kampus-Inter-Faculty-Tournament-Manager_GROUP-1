package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;

@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        String email = request.getParameter("email");
        String password = request.getParameter("password");

        try (Connection conn = DBConnection.getConnection()) {
            String sql = "SELECT * FROM USERS WHERE EMAIL = ? AND PASSWORD = ?";
            PreparedStatement stmt = conn.prepareStatement(sql);
            stmt.setString(1, email);
            stmt.setString(2, password);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String role = rs.getString("ROLE");
                if (role != null) {
                    role = role.trim();
                }
                
                HttpSession session = request.getSession();
                session.setAttribute("userEmail", email);
                session.setAttribute("userRole", role);

                // Pengalihan mengikut peranan pangkalan data
                if ("Manager".equalsIgnoreCase(role) || "Team Manager".equalsIgnoreCase(role)) {
                    response.sendRedirect("manager_dashboard.html");
                } else {
                    response.sendRedirect("dashboard.html");
                }
            } else {
                response.sendRedirect("login.html?status=invalid");
            }

        } catch (Exception e) {
            e.printStackTrace();
            response.sendRedirect("login.html?status=error");
        }
    }
}