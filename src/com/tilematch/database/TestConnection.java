
package tilematch.database;

import java.sql.Connection;
import java.sql.SQLException;

public class TestConnection {

    public static void main(String[] args) {

        try {
            Connection connection = DatabaseConnection.getConnection();

            System.out.println("================================");
            System.out.println("DATABASE CONNECTION SUCCESSFUL!");
            System.out.println("Database: tilematch_db");
            System.out.println("================================");

            connection.close();

        } catch (SQLException e) {
            System.out.println("DATABASE CONNECTION FAILED!");
            System.out.println("Error: " + e.getMessage());
        }
    }
}
