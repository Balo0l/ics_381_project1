package org.example.horse_race_database_system;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class Db {
    private static final String URL  = "jdbc:mysql://localhost:3306/horse_racing?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "hrapp";          // your DB user
    private static final String PASS = "root1234";   // your DB password
    private Db() {}
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}
