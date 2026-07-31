package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getAdminUsers")
public class GetAdminUsersServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder("[");
        // Menggunakan kolum sebenar dari jadual USERS
        String sql = "SELECT ID, FULL_NAME, EMAIL, FACULTY, ROLE FROM USERS";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                first = false;

                String fullName = rs.getString("FULL_NAME");
                String email = rs.getString("EMAIL");
                String faculty = rs.getString("FACULTY");
                String role = rs.getString("ROLE");

                json.append("{")
                    .append("\"id\":").append(rs.getInt("ID")).append(",")
                    .append("\"fullName\":\"").append(fullName != null ? fullName.replace("\"", "\\\"") : "").append("\",")
                    .append("\"email\":\"").append(email != null ? email.replace("\"", "\\\"") : "").append("\",")
                    .append("\"faculty\":\"").append(faculty != null ? faculty.replace("\"", "\\\"") : "-").append("\",")
                    .append("\"role\":\"").append(role != null ? role.replace("\"", "\\\"") : "").append("\"")
                    .append("}");
            }

        } catch (Exception e) {
            e.printStackTrace();
        }

        json.append("]");
        out.print(json.toString());
        out.flush();
    }
}