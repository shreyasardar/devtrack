
package devtrack_api;
import java.time.Instant;
import java.sql.*;
import java.util.*;

public class DataMigration {

    private static final String[] TABLES = {
        "projects",
        "labels",
        "issues",
        "issue_labels",
        "comments",
        "activities",
        "notifications",
        "git_commits",
        "webhook_deliveries"
    };

    private static final String[] ID_TABLES = {
        "projects", "labels", "issues", "comments",
        "activities", "notifications", "git_commits",
        "webhook_deliveries"
    };

    private static final Map<Long, Long> USER_ID_MAP =
            new HashMap<>();

    private static long count(Connection connection, String table)
            throws SQLException {
        try (Statement st = connection.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT COUNT(*) FROM " + table)) {
            rs.next();
            return rs.getLong(1);
        }
    }

    private static void verifyDestinationIsEmpty(Connection neon)
            throws SQLException {
        for (String table : TABLES) {
            long records = count(neon, table);

            if (records != 0) {
                throw new SQLException(
                    "Safety check failed: Neon table " + table
                    + " contains " + records + " records."
                );
            }
        }
        System.out.println("Safety check passed: destination tables are empty.");
    }

    private static void buildUserMapping(
            Connection sqlite, Connection neon) throws SQLException {

        Map<String, Long> neonUsers = new HashMap<>();

        try (Statement st = neon.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, email FROM users")) {
            while (rs.next()) {
                neonUsers.put(
                    rs.getString("email").trim().toLowerCase(),
                    rs.getLong("id")
                );
            }
        }

        try (Statement st = sqlite.createStatement();
             ResultSet rs = st.executeQuery(
                     "SELECT id, email FROM users")) {
            while (rs.next()) {
                long localId = rs.getLong("id");
                String email = rs.getString("email")
                        .trim().toLowerCase();

                Long neonId = neonUsers.get(email);

                if (neonId == null) {
                    throw new SQLException(
                        "No matching Neon user for email: " + email
                    );
                }

                USER_ID_MAP.put(localId, neonId);
                System.out.println(
                    "User mapped: SQLite ID " + localId
                    + " -> Neon ID " + neonId
                );
            }
        }
    }

    private static Object convertValue(
            Object value, String pgType, String column)
            throws SQLException {

        if (value == null) {
            return null;
        }

        String type = pgType.toLowerCase();

      if (type.contains("timestamp")) {

    if (value instanceof Timestamp) {
        return value;
    }

    // SQLite timestamp stored as milliseconds
    if (value instanceof Number) {
        return Timestamp.from(
            Instant.ofEpochMilli(
                ((Number) value).longValue()
            )
        );
    }

    String date = value.toString().trim().replace('T', ' ');

    if (date.endsWith("Z")) {
        date = date.substring(0, date.length() - 1);
    }

    try {
        return Timestamp.valueOf(date);
    } catch (IllegalArgumentException e) {
        throw new SQLException(
            "Cannot convert timestamp in column "
            + column + ": " + value, e
        );
    }
}

        if (type.equals("bool") || type.equals("boolean")) {
            if (value instanceof Boolean) {
                return value;
            }

            if (value instanceof Number) {
                return ((Number) value).intValue() != 0;
            }

            String text = value.toString().trim();
            return text.equalsIgnoreCase("true")
                    || text.equals("1");
        }

        if (type.equals("int8") || type.equals("bigint")) {
            if (value instanceof Number) {
                return ((Number) value).longValue();
            }
        }

        return value;
    }

    private static void migrateTable(
            Connection sqlite, Connection neon, String table)
            throws SQLException {

        String selectSql = "SELECT * FROM " + table;

        try (Statement sourceStatement = sqlite.createStatement();
             ResultSet source = sourceStatement.executeQuery(selectSql)) {

            ResultSetMetaData sourceMeta = source.getMetaData();
            int columnCount = sourceMeta.getColumnCount();

            StringBuilder columns = new StringBuilder();
            StringBuilder placeholders = new StringBuilder();

            for (int i = 1; i <= columnCount; i++) {
                if (i > 1) {
                    columns.append(", ");
                    placeholders.append(", ");
                }

                columns.append(sourceMeta.getColumnName(i));
                placeholders.append("?");
            }

            String insertSql =
                    "INSERT INTO " + table + " ("
                    + columns + ") VALUES ("
                    + placeholders + ")";

            String[] targetTypes = new String[columnCount];

            try (Statement targetStatement = neon.createStatement();
                 ResultSet targetMeta = targetStatement.executeQuery(
                         "SELECT * FROM " + table + " WHERE 1=0")) {

                ResultSetMetaData meta = targetMeta.getMetaData();

                for (int i = 1; i <= columnCount; i++) {
                    targetTypes[i - 1] =
                            meta.getColumnTypeName(i);
                }
            }

            int inserted = 0;

            try (PreparedStatement insert =
                         neon.prepareStatement(insertSql)) {

                while (source.next()) {

                    for (int i = 1; i <= columnCount; i++) {
                        String column = sourceMeta
                                .getColumnName(i);

                        Object value = source.getObject(i);

                        // Map SQLite user IDs to existing Neon user IDs.
                        if (value != null &&
                                (column.equalsIgnoreCase("user_id")
                                || column.equalsIgnoreCase("assignee_id"))) {

                            long oldUserId =
                                    ((Number) value).longValue();

                            Long newUserId =
                                    USER_ID_MAP.get(oldUserId);

                            if (newUserId == null) {
                                throw new SQLException(
                                    "Missing user mapping for "
                                    + column + ": " + oldUserId
                                );
                            }

                            value = newUserId;
                        }

                        value = convertValue(
                                value,
                                targetTypes[i - 1],
                                column
                        );

                        if (value == null) {
                            insert.setNull(
                                i,
                                sourceMeta.getColumnType(i)
                            );
                        } else {
                            insert.setObject(i, value);
                        }
                    }

                    insert.executeUpdate();
                    inserted++;
                }
            }

            System.out.println(
                table + ": " + inserted + " records inserted."
            );
        }
    }

    private static void resetIdentitySequences(Connection neon)
            throws SQLException {

        for (String table : ID_TABLES) {
            String sql =
                "SELECT setval("
                + "pg_get_serial_sequence('public."
                + table + "', 'id'), "
                + "COALESCE(MAX(id), 1), "
                + "MAX(id) IS NOT NULL"
                + ") FROM public." + table;

            try (Statement st = neon.createStatement()) {
                st.executeQuery(sql).close();
            }
        }

        System.out.println("Identity sequences reset successfully.");
    }

    public static void main(String[] args) {

        String neonUrl = System.getenv("NEON_JDBC_URL");

        if (neonUrl == null || neonUrl.isBlank()) {
            System.out.println("Neon connection URL is missing.");
            return;
        }

        try (
            Connection sqlite =
                DriverManager.getConnection("jdbc:sqlite:devtrack.db");
            Connection neon =
                DriverManager.getConnection(neonUrl)
        ) {
            neon.setAutoCommit(false);

            try {
                verifyDestinationIsEmpty(neon);

                buildUserMapping(sqlite, neon);

                for (String table : TABLES) {
                    migrateTable(sqlite, neon, table);
                }

                resetIdentitySequences(neon);

                neon.commit();

                System.out.println("\nMigration committed successfully!");

                System.out.println("\nFinal Neon record counts:");

                for (String table : TABLES) {
                    System.out.println(
                        table + ": " + count(neon, table)
                    );
                }

            } catch (Exception e) {
                neon.rollback();
                System.out.println(
                    "\nMigration failed. All changes rolled back."
                );
                throw e;
            }

        } catch (Exception e) {
            System.out.println("ERROR: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
