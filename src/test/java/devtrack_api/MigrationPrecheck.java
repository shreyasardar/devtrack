
package devtrack_api;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.Statement;

public class MigrationPrecheck {

    static String[] tables = {
        "users", "projects", "issues", "comments",
        "labels", "issue_labels", "activities",
        "notifications", "git_commits", "webhook_deliveries"
    };

    static void printCounts(Connection connection, String database)
            throws Exception {

        System.out.println("\n" + database);

        for (String table : tables) {
            try (Statement statement = connection.createStatement();
                 ResultSet result = statement.executeQuery(
                     "SELECT COUNT(*) FROM " + table)) {

                result.next();
                System.out.println(table + ": " + result.getInt(1));
            }
        }
    }

    public static void main(String[] args) throws Exception {

        String neonUrl = System.getenv("NEON_JDBC_URL");

        if (neonUrl == null || neonUrl.isBlank()) {
            throw new Exception("Neon URL is missing.");
        }

        try (Connection sqlite =
                 DriverManager.getConnection("jdbc:sqlite:devtrack.db");
             Connection neon =
                 DriverManager.getConnection(neonUrl)) {

            printCounts(sqlite, "LOCAL SQLITE");
            printCounts(neon, "NEON POSTGRESQL");

            System.out.println("\nPre-migration check completed.");
        }
    }
}
