
package devtrack_api;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class MigrationConnectionTest {
    public static void main(String[] args) {
        String url = System.getenv("NEON_JDBC_URL");

        if (url == null || url.isBlank()) {
            System.out.println("Neon connection URL is missing.");
            return;
        }

        try (
            Connection connection = DriverManager.getConnection(url);
            Statement statement = connection.createStatement();
            ResultSet result = statement.executeQuery("SELECT 1")
        ) {
            if (result.next()) {
                System.out.println("Neon connection successful!");
            }
        } catch (Exception e) {
            System.out.println("Connection failed: " + e.getMessage());
        }
    }
}
