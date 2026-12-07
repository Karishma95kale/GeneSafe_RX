import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Scanner;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Utility to safely provision doctor accounts in MySQL 'genesafe_rx.users'.
 *
 * Requirements:
 *  - Hashes passwords using BCrypt (work factor 12) before storage.
 *  - Verifies that username and email do not already exist.
 *  - Never silently overwrites an existing account's password or details.
 *  - Does NOT log or print plaintext passwords or hashes to console/logs.
 *  - Uses parameterized PreparedStatement queries.
 *
 * Usage:
 *   java -cp ".;lib/*;src" CreateDoctorAccount [username] [email] "[Full Name]" [password]
 * Or run with no arguments for interactive prompt.
 */
public class CreateDoctorAccount {

    private static final int BCRYPT_WORK_FACTOR = 12;

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   GeneSafeRx — Secure Doctor Account Provisioning");
        System.out.println("==================================================");

        String username;
        String email;
        String fullName;
        String password;

        if (args.length >= 4) {
            username = args[0].trim();
            email = args[1].trim();
            fullName = args[2].trim();
            password = args[3];
        } else {
            // Interactive CLI mode
            Scanner scanner = new Scanner(System.in);
            System.out.print("Enter doctor username: ");
            username = scanner.nextLine().trim();

            System.out.print("Enter doctor email: ");
            email = scanner.nextLine().trim();

            System.out.print("Enter doctor full name (e.g. Dr. Jane Smith, MD): ");
            fullName = scanner.nextLine().trim();

            System.out.print("Enter secure password: ");
            if (System.console() != null) {
                char[] passChars = System.console().readPassword();
                password = new String(passChars);
            } else {
                password = scanner.nextLine();
            }
        }

        if (username.isEmpty() || email.isEmpty() || fullName.isEmpty() || password.isEmpty()) {
            System.err.println("Error: All fields (username, email, full name, password) are strictly required.");
            System.exit(1);
        }

        if (password.length() < 6) {
            System.err.println("Error: Password must be at least 6 characters long.");
            System.exit(1);
        }

        boolean success = createDoctor(username, email, fullName, password);
        if (success) {
            System.out.println("\nSUCCESS: Doctor account '" + username + "' successfully provisioned.");
            System.out.println("Role: DOCTOR | Status: ACTIVE | Password: Hashed with BCrypt");
        } else {
            System.err.println("\nFAILED: Account creation aborted. Review error messages above.");
            System.exit(1);
        }
    }

    /**
     * Programmatic API to create a doctor account.
     *
     * @param username Unique username
     * @param email Unique email address
     * @param fullName Full practitioner name
     * @param password Plaintext password (hashed before insertion)
     * @return true if created successfully, false if duplicate or error
     */
    public static boolean createDoctor(String username, String email, String fullName, String password) {
        if (username == null || username.trim().isEmpty() ||
            email == null || email.trim().isEmpty() ||
            fullName == null || fullName.trim().isEmpty() ||
            password == null || password.isEmpty()) {
            System.err.println("Error: Incomplete account details provided.");
            return false;
        }

        username = username.trim();
        email = email.trim();
        fullName = fullName.trim();

        String checkSql = "SELECT user_id, username, email FROM users WHERE username = ? OR email = ?";
        String insertSql = "INSERT INTO users (username, email, password_hash, full_name, role, is_active) " +
                           "VALUES (?, ?, ?, ?, 'DOCTOR', TRUE)";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("Error: Unable to connect to database. Ensure MySQL service is running.");
                return false;
            }

            // Check for existing account to avoid silent overwrite
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        String existingUser = rs.getString("username");
                        String existingEmail = rs.getString("email");
                        if (username.equalsIgnoreCase(existingUser)) {
                            System.err.println("Error: Username '" + username + "' already exists. Silent overwrite is forbidden.");
                        } else {
                            System.err.println("Error: Email '" + email + "' is already registered to another account. Silent overwrite is forbidden.");
                        }
                        return false;
                    }
                }
            }

            // Securely hash password with BCrypt
            String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_WORK_FACTOR));

            // Insert new doctor record
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, email);
                insertStmt.setString(3, hashedPassword);
                insertStmt.setString(4, fullName);

                int rowsAffected = insertStmt.executeUpdate();
                return rowsAffected > 0;
            }

        } catch (SQLException e) {
            System.err.println("Database error provisioning doctor account: " + e.getMessage());
            return false;
        }
    }
}
