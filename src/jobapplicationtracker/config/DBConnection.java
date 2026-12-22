package jobapplicationtracker.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Opens connections to the MySQL database.
 * Run this file on its own (Shift+F6) to test the connection.
 */
public class DBConnection {

    // ---- Change these to match your MySQL / XAMPP setup ----
    private static final String HOST = "localhost";
    private static final int PORT = 3306;
    private static final String DATABASE = "job_tracker";   // <- the database name you see in phpMyAdmin
    private static final String USER = "root";
    private static final String PASSWORD = "";              // XAMPP default is empty

    private static final String URL = "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
            + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Singapore";

    private DBConnection() {
    }

    /** Always use try-with-resources so the connection is closed after use. */
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // =====================================================================
    // Connection test
    // =====================================================================
    public static void main(String[] args) {
        try (Connection con = getConnection()) {
            System.out.println("CONNECTED to database: " + con.getCatalog());
            printCount(con, "companies");
            printCount(con, "applications");
        } catch (SQLException e) {
            System.out.println("CONNECTION FAILED: " + e.getMessage());
        }
    }

    private static void printCount(Connection con, String table) {
        try (PreparedStatement ps = con.prepareStatement("SELECT COUNT(*) FROM " + table);
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                System.out.println("  table '" + table + "' found, rows: " + rs.getInt(1));
            }
        } catch (SQLException e) {
            System.out.println("  table '" + table + "' NOT found: " + e.getMessage());
        }
    }
}