package org.example.horse_race_database_system;

import java.sql.*;

public class TestConnection {
    public static void main(String[] args) {
        String url = "jdbc:mysql://localhost:3306/racing?useSSL=false&serverTimezone=UTC";
        String user = "root";
        String pass = "root1234";

        try (Connection conn = DriverManager.getConnection(url, user, pass)) {
            System.out.println("✅ Connected successfully!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}
