package com.colegio.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class Db {
    public static Connection getConnection() throws SQLException {
        String url = Config.get("APP_DB_URL", "jdbc:mysql://localhost:3306/aplicacion_web_db?allowPublicKeyRetrieval=true&serverTimezone=UTC");
        String user = Config.get("APP_DB_USER", "ricardo");
        String pass = Config.get("APP_DB_PASS", "SoBriN01");

        return DriverManager.getConnection(url, user, pass);
    }
}
