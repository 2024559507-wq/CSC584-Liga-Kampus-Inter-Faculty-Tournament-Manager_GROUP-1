package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.io.PrintWriter;
import java.sql.*;

@WebServlet("/getTeamsList")
public class GetTeamsListServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");
        PrintWriter out = response.getWriter();

        StringBuilder json = new StringBuilder("[");
        // Menyemak kolum ID, NAME, dan FACULTY dari jadual TEAMS
        String sql = "SELECT ID, NAME, FACULTY FROM TEAMS";

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            boolean first = true;
            while (rs.next()) {
                if (!first) {
                    json.append(",");
                }
                first = false;

                String teamName = rs.getString("NAME");
                String faculty = rs.getString("FACULTY");

                json.append("{")
                    .append("\"id\":").append(rs.getInt("ID")).append(",")
                    .append("\"name\":\"").append(teamName != null ? teamName.replace("\"", "\\\"") : "").append("\",")
                    .append("\"faculty\":\"").append(faculty != null ? faculty.replace("\"", "\\\"") : "").append("\"")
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