package com.ligakampus.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // URL Apache Derby Network Server di NetBeans (Port 1527)
    private static final String URL = "jdbc:derby://localhost:1527/liga_kampus;create=true";
    private static final String USER = "ligakampus";
    private static final String PASSWORD = "123";

    public static Connection getConnection() throws SQLException, ClassNotFoundException {
        try {
            // Indslag Client Driver Apache Derby
            Class.forName("org.apache.derby.jdbc.ClientDriver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            // Jika ClientDriver tidak dijumpai, cuba EmbeddedDriver sebagai fallback
            try {
                Class.forName("org.apache.derby.jdbc.EmbeddedDriver");
                return DriverManager.getConnection("jdbc:derby:liga_kampus;create=true", USER, PASSWORD);
            } catch (ClassNotFoundException ex) {
                throw new ClassNotFoundException("Derby JDBC Driver tidak dijumpai dalam Classpath GlassFish!", ex);
            }
        }
    }
}