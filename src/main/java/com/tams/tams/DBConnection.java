package com.tams.tams;

import java.sql.*;

public class DBConnection {
    private static Connection connection;
    private static Statement statement;
    private static ResultSet resultSet;

    public static ResultSet readDB(String query) throws SQLException {
        connection = DriverManager.getConnection(Env.get("DB_URL", "jdbc:mysql://localhost:3307/tams"), Env.get("DB_USERNAME", "root"), Env.get("DB_PASSWORD", ""));
        statement = connection.createStatement();
        resultSet = statement.executeQuery(query);
        return resultSet;
    }

    public static void updateDB(String query) throws SQLException {
        connection = DriverManager.getConnection(Env.get("DB_URL", "jdbc:mysql://localhost:3307/tams"), Env.get("DB_USERNAME", "root"), Env.get("DB_PASSWORD", ""));
        statement = connection.createStatement();
        statement.executeUpdate(query);
    }
}
