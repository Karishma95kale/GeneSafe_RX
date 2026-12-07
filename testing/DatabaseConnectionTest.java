import java.sql.Connection;
import java.sql.SQLException;

public class DatabaseConnectionTest {

    public static void main(String[] args) {
        System.out.println("=== STEP 6B: TESTING MYSQL JDBC CONNECTION ===");
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn != null && !conn.isClosed()) {
                System.out.println("MySQL connection successful.");
                System.out.println("Connected to URL: " + conn.getMetaData().getURL());
                System.out.println("Database Product: " + conn.getMetaData().getDatabaseProductName() + " " + conn.getMetaData().getDatabaseProductVersion());
            } else {
                System.err.println("Connection attempt returned null or closed connection.");
            }
        } catch (SQLException e) {
            System.err.println("Connection Test Failed: " + e.getMessage());
            System.out.println("\nNote: Configurable DB parameters can be supplied via environment variables (DB_USER, DB_PASS, DB_HOST, DB_PORT, DB_NAME) or System Properties (-Ddb.user=... -Ddb.pass=...).");
        }
    }
}
