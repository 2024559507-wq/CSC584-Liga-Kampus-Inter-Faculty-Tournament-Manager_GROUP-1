package com.ligakampus.servlet;

import com.ligakampus.config.DBConnection;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.*;
import java.io.IOException;
import java.sql.*;
import java.util.*;

@WebServlet("/standings")
public class StandingsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response) 
            throws ServletException, IOException {
        
        List<Map<String, Object>> standings = new ArrayList<>();
        List<Map<String, Object>> topScorers = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection()) {
            Statement stmtTeams = conn.createStatement();
            ResultSet rsTeams = stmtTeams.executeQuery("SELECT * FROM teams");
            
            while (rsTeams.next()) {
                int teamId = rsTeams.getInt("id");
                String teamName = rsTeams.getString("team_name");
                int played = 0, wins = 0, draws = 0, losses = 0, points = 0;

                PreparedStatement pStmt = conn.prepareStatement(
                    "SELECT * FROM fixtures WHERE status='Submitted' AND (home_team_id=? OR away_team_id=?)"
                );
                pStmt.setInt(1, teamId);
                pStmt.setInt(2, teamId);
                ResultSet rsMatches = pStmt.executeQuery();

                while (rsMatches.next()) {
                    played++;
                    boolean isHome = (rsMatches.getInt("home_team_id") == teamId);
                    int teamScore = isHome ? rsMatches.getInt("home_score") : rsMatches.getInt("away_score");
                    int oppScore = isHome ? rsMatches.getInt("away_score") : rsMatches.getInt("home_score");

                    if (teamScore > oppScore) { wins++; points += 3; }
                    else if (teamScore == oppScore) { draws++; points += 1; }
                    else { losses++; }
                }

                Map<String, Object> teamStat = new HashMap<>();
                teamStat.put("name", teamName);
                teamStat.put("played", played);
                teamStat.put("wins", wins);
                teamStat.put("draws", draws);
                teamStat.put("losses", losses);
                teamStat.put("pts", points);
                standings.add(teamStat);
            }

            standings.sort((a, b) -> (Integer) b.get("pts") - (Integer) a.get("pts"));

            Statement stmtScorers = conn.createStatement();
            ResultSet rsScorers = stmtScorers.executeQuery(
                "SELECT p.player_name, t.team_name, p.goals FROM players p " +
                "JOIN teams t ON p.team_id = t.id ORDER BY p.goals DESC LIMIT 10"
            );

            while (rsScorers.next()) {
                Map<String, Object> scorer = new HashMap<>();
                scorer.put("player", rsScorers.getString("player_name"));
                scorer.put("team", rsScorers.getString("team_name"));
                scorer.put("goals", rsScorers.getInt("goals"));
                topScorers.add(scorer);
            }

        } catch (Exception e) {
            throw new ServletException("Error loading standings", e);
        }

        request.setAttribute("standings", standings);
        request.setAttribute("topScorers", topScorers);
        request.getRequestDispatcher("standings.jsp").forward(request, response);
    }
}