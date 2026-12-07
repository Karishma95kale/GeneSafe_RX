import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;
import java.io.Console;
import java.util.Arrays;


import org.mindrot.jbcrypt.BCrypt;

/**
 * Secure CLI utility to provision an ADMIN account in the GeneSafeRx MySQL database.
 *
 * Requirements:
 *  - Interactive hidden password input with confirmation.
 *  - Minimum password length of 12 characters (enforced).
 *  - No plaintext passwords accepted via command‑line arguments.
 *  - Uses BCrypt with work factor 12.
 *  - Inserts a row with role='ADMIN' and is_active=TRUE.
 *  - Prevents duplicate username/email.
 *  - Relies on DatabaseConnection for DB credentials (requires DB_* env vars).
 */
public class CreateAdminAccount {

    private static final int BCRYPT_WORK_FACTOR = 12;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   GeneSafeRx — Secure ADMIN Account Provisioning");
        System.out.println("==================================================");

        Scanner scanner = new Scanner(System.in);
        System.out.print("Enter admin username: ");
        String username = scanner.nextLine().trim();

        System.out.print("Enter admin email: ");
        String email = scanner.nextLine().trim();

        System.out.print("Enter admin full name (e.g. Dr. John Doe, MD): ");
        String fullName = scanner.nextLine().trim();

        // Prompt for password (hidden) and confirmation
        String password = null;
        // Prompt for password (hidden) and confirmation
        Console console = System.console();
        if (console == null) {
            System.err.println("Error: Hidden password input requires a console.");
            System.exit(1);
        }
        char[] pwChars = null;
        char[] confirmChars = null;
        while (true) {
            System.out.print("Enter secure password (min 12 chars): ");
            pwChars = console.readPassword();
            if (pwChars == null) {
                System.err.println("Error: Unable to read password.");
                continue;
            }
            if (pwChars.length < 12) {
                System.err.println("Error: Password must be at least 12 characters.");
                Arrays.fill(pwChars, '\0');
                continue;
            }
            System.out.print("Confirm password: ");
            confirmChars = console.readPassword();
            if (confirmChars == null) {
                System.err.println("Error: Unable to read password confirmation.");
                Arrays.fill(pwChars, '\0');
                continue;
            }
            if (!java.util.Arrays.equals(pwChars, confirmChars)) {
                System.err.println("Error: Passwords do not match. Retry.");
                Arrays.fill(pwChars, '\0');
                Arrays.fill(confirmChars, '\0');
                continue;
            }
            password = new String(pwChars);
            Arrays.fill(pwChars, '\0');
            Arrays.fill(confirmChars, '\0');
            break;
        }

        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            System.err.println("Error: All fields are required.");
            System.exit(1);
        }

        boolean success = createAdmin(username, email, fullName, password);
        if (success) {
            System.out.println("\nSUCCESS: ADMIN account '" + username + "' provisioned.");
        } else {
            System.err.println("\nFAILED: ADMIN account provisioning aborted.");
            System.exit(1);
        }
    }

    /**
     * Creates an ADMIN user in the database.
     */
    public static boolean createAdmin(String username, String email, String fullName, String password) {
        // Basic validation
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty() ||
            password == null || password.isEmpty()) {
            System.err.println("Error: Incomplete account details.");
            return false;
        }

        String checkSql = "SELECT user_id FROM users WHERE username = ? OR email = ?";
        String insertSql = "INSERT INTO users (username, email, password_hash, full_name, role, is_active) VALUES (?, ?, ?, ?, 'ADMIN', TRUE)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            // Check duplicates
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        System.err.println("Error: Username or email already exists. Abort.");
                        return false;
                    }
                }
            }

            // Hash password
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_WORK_FACTOR));

            // Insert admin row
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, email);
                insertStmt.setString(3, hashedPassword);
                insertStmt.setString(4, fullName);
                int rows = insertStmt.executeUpdate();
                return rows > 0;
            }

        } catch (SQLException e) {
            System.err.println("Database error provisioning ADMIN account: " + e.getMessage());
            return false;
        }
    }
}
