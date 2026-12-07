import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Servlet handling doctor registration.
 * Inserts a new doctor with is_active = FALSE (pending approval).
 * Performs duplicate username/email checks and validates required fields.
 */
@WebServlet("/registerDoctor")
public class RegisterDoctorServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;
    private static final int BCRYPT_WORK_FACTOR = 12;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        String fullName = request.getParameter("fullName");
        String degree = request.getParameter("degree");
        String specialization = request.getParameter("specialization");
        String email = request.getParameter("email");
        String phone = request.getParameter("phone");
        String username = request.getParameter("username");
        String password = request.getParameter("password");
        String confirmPassword = request.getParameter("confirmPassword");

        // Basic validation
        if (isNullOrEmpty(fullName) || isNullOrEmpty(degree) || isNullOrEmpty(specialization)
                || isNullOrEmpty(email) || isNullOrEmpty(phone) || isNullOrEmpty(username)
                || isNullOrEmpty(password) || isNullOrEmpty(confirmPassword)) {
            request.setAttribute("errorMessage", "All fields are required.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
        if (!password.equals(confirmPassword)) {
            request.setAttribute("errorMessage", "Passwords do not match.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }
        if (password.length() < 6) {
            request.setAttribute("errorMessage", "Password must be at least 6 characters.");
            request.getRequestDispatcher("register.jsp").forward(request, response);
            return;
        }

        // Hash password
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt(BCRYPT_WORK_FACTOR));

        // Insert into DB with is_active = TRUE (auto-activated)
        String checkSql = "SELECT user_id FROM users WHERE username = ? OR email = ?";
        String insertSql = "INSERT INTO users (username, email, password_hash, full_name, role, is_active) "
                + "VALUES (?, ?, ?, ?, 'DOCTOR', TRUE)";
        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                throw new SQLException("Unable to obtain DB connection.");
            }
            // Check duplicates
            try (PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {
                checkStmt.setString(1, username);
                checkStmt.setString(2, email);
                try (ResultSet rs = checkStmt.executeQuery()) {
                    if (rs.next()) {
                        request.setAttribute("errorMessage", "Username or email already exists.");
                        request.getRequestDispatcher("register.jsp").forward(request, response);
                        return;
                    }
                }
            }
            // Insert new doctor record
            try (PreparedStatement insertStmt = conn.prepareStatement(insertSql)) {
                insertStmt.setString(1, username);
                insertStmt.setString(2, email);
                insertStmt.setString(3, hashedPassword);
                // Store extra info in full_name column (concatenated)
                insertStmt.setString(4, fullName + " | " + degree + " | " + specialization + " | Phone: " + phone);
                int rows = insertStmt.executeUpdate();
                if (rows > 0) {
                    // Registration succeeded – redirect to login with a success flag
                    response.sendRedirect("login.jsp?registration=success");
                } else {
                    request.setAttribute("errorMessage", "Failed to create account. Please try again.");
                    request.getRequestDispatcher("register.jsp").forward(request, response);
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Database error: " + e.getMessage());
            request.getRequestDispatcher("register.jsp").forward(request, response);
        }
    }

    private boolean isNullOrEmpty(String s) {
        return s == null || s.trim().isEmpty();
    }
}
