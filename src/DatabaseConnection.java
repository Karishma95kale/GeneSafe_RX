import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String DEFAULT_HOST = "localhost";
    private static final String DEFAULT_PORT = "3306";
    private static final String DEFAULT_DB = "genesafe_rx";
    // No default user/pass – must be supplied via env vars or system properties
    private static final String DEFAULT_USER = "";
    private static final String DEFAULT_PASS = "";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found on classpath: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String host = System.getProperty("db.host", System.getenv().getOrDefault("DB_HOST", DEFAULT_HOST));
        String port = System.getProperty("db.port", System.getenv().getOrDefault("DB_PORT", DEFAULT_PORT));
        String dbName = System.getProperty("db.name", System.getenv().getOrDefault("DB_NAME", DEFAULT_DB));
        String user = System.getProperty("db.user", System.getenv().getOrDefault("DB_USER", DEFAULT_USER));
        String pass = System.getProperty("db.pass", System.getenv().getOrDefault("DB_PASS", DEFAULT_PASS));

        // Validate required environment variables
        if (user == null || user.isEmpty()) {
            throw new IllegalStateException("Missing required DB_USER environment variable");
        }
        if (pass == null || pass.isEmpty()) {
            throw new IllegalStateException("Missing required DB_PASS environment variable");
        }

        String url = "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

        try {
            return DriverManager.getConnection(url, user, pass);
        } catch (SQLException e) {
            System.err.println("Database connection failed for database '" + dbName + "' on " + host + ":" + port + " (User: " + user + ")");
            throw new SQLException("Unable to connect to MySQL database '" + dbName + "': " + e.getMessage(), e.getSQLState(), e.getErrorCode());
        }
    }
}
