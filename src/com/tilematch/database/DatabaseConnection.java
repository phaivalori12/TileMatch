package tilematch.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseConnection {
    private static final String DATABASE_NAME = "tilematch_db";
    private static final String SERVER_URL = "jdbc:mysql://localhost:3306/";
    private static final String URL = SERVER_URL + DATABASE_NAME;
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public static void initializeDatabase() throws SQLException {
        try (Connection conn = DriverManager.getConnection(SERVER_URL, USERNAME, PASSWORD);
             Statement st = conn.createStatement()) {
            st.executeUpdate("CREATE DATABASE IF NOT EXISTS " + DATABASE_NAME
                    + " CHARACTER SET utf8mb4");
        }

        try (Connection conn = getConnection();
             Statement st = conn.createStatement()) {
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS player ("
                    + "player_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "player_name VARCHAR(100) NOT NULL UNIQUE, "
                    + "password VARCHAR(255) NOT NULL"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
            st.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS gamehistory ("
                    + "history_id INT NOT NULL AUTO_INCREMENT PRIMARY KEY, "
                    + "player_id INT NOT NULL, "
                    + "difficulty VARCHAR(30) NOT NULL, "
                    + "score INT NOT NULL, "
                    + "time_used INT NOT NULL, "
                    + "played_at DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP, "
                    + "FOREIGN KEY (player_id) REFERENCES player(player_id)"
                    + ") ENGINE=InnoDB DEFAULT CHARSET=utf8mb4");
        }
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
