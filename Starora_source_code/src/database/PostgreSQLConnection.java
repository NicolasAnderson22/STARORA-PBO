package database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class PostgreSQLConnection {
    // Sesuaikan PASSWORD dengan password PostgreSQL yang kamu buat di pgAdmin.
    private static final String URL = "jdbc:postgresql://127.0.0.1:5432/starora_db";
    private static final String USER = "postgres";
    private static final String PASSWORD = "GANTI_DENGAN_PASSWORD_POSTGRESQL_KAMU";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "PostgreSQL JDBC Driver tidak ditemukan. Pastikan file postgresql-*.jar ada di folder lib.", e
            );
        }

        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Gagal terhubung ke PostgreSQL: " + e.getMessage());
            throw e;
        }
    }
}
