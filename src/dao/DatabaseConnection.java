package dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {
    private static DatabaseConnection instance;
    private Connection connection;

    private static final String URL = "jdbc:mysql://localhost:3306/hastane_randevu_db?useSSL=false&serverTimezone=UTC";
    private static final String KULLANICI = "root";
    private static final String SIFRE = "1234";

    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, KULLANICI, SIFRE);
        } catch (ClassNotFoundException | SQLException e) {
            throw new RuntimeException("Veritabani baglantisi kurulamadi: " + e.getMessage(), e);
        }
    }

    public static synchronized DatabaseConnection getInstance() {
        if (instance == null) {
            instance = new DatabaseConnection();
        } else {
            try {
                if (instance.connection == null || instance.connection.isClosed()) {
                    instance.connection = DriverManager.getConnection(URL, KULLANICI, SIFRE);
                }
            } catch (SQLException e) {
                throw new RuntimeException("Baglanti yenilenemedi: " + e.getMessage(), e);
            }
        }
        return instance;
    }

    public Connection getConnection() {
        return connection;
    }
}