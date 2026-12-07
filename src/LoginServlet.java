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
import javax.servlet.http.HttpSession;

import org.mindrot.jbcrypt.BCrypt;

/**
 * LoginServlet handles secure practitioner authentication.
 * Verifies credentials against the MySQL 'users' table using BCrypt.
 * Establishes an authenticated session upon successful verification.
 */
@WebServlet("/login")
public class LoginServlet extends HttpServlet {

    private static final long serialVersionUID = 1L;
    private static final String GENERIC_ERROR = "Invalid username or password.";

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session != null && Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");
            return;
        }
        request.getRequestDispatcher("/login.jsp").forward(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String username = request.getParameter("username");
        String password = request.getParameter("password");

        if (username == null || username.trim().isEmpty() || password == null || password.isEmpty()) {
            request.setAttribute("errorMessage", GENERIC_ERROR);
            request.getRequestDispatcher("/login.jsp").forward(request, response);
            return;
        }

        username = username.trim();

        String querySql = "SELECT user_id, username, email, password_hash, full_name, role, is_active " +
                          "FROM users WHERE username = ?";
        String updateLoginSql = "UPDATE users SET last_login = CURRENT_TIMESTAMP WHERE user_id = ?";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                System.err.println("Login Error: Unable to establish database connection.");
                request.setAttribute("errorMessage", "Database connection error. Please try again later.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            int userId = -1;
            String dbUsername = null;
            String email = null;
            String passwordHash = null;
            String fullName = null;
            String role = null;
            boolean isActive = false;
            boolean userFound = false;

            try (PreparedStatement pstmt = conn.prepareStatement(querySql)) {
                pstmt.setString(1, username);
                try (ResultSet rs = pstmt.executeQuery()) {
                    if (rs.next()) {
                        userFound = true;
                        userId = rs.getInt("user_id");
                        dbUsername = rs.getString("username");
                        email = rs.getString("email");
                        passwordHash = rs.getString("password_hash");
                        fullName = rs.getString("full_name");
                        role = rs.getString("role");
                        isActive = rs.getBoolean("is_active");
                    }
                }
            }

            // Reject unknown user with generic message
            if (!userFound) {
                request.setAttribute("errorMessage", GENERIC_ERROR);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // Check if account is inactive
            if (!isActive) {
                request.setAttribute("errorMessage", "Account is inactive. Please contact your system administrator.");
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // Verify BCrypt password hash
            boolean passwordMatches = false;
            try {
                if (passwordHash != null && !passwordHash.isEmpty()) {
                    passwordMatches = BCrypt.checkpw(password, passwordHash);
                }
            } catch (Exception ex) {
                System.err.println("Password verification error: " + ex.getMessage());
                passwordMatches = false;
            }

            if (!passwordMatches) {
                request.setAttribute("errorMessage", GENERIC_ERROR);
                request.getRequestDispatcher("/login.jsp").forward(request, response);
                return;
            }

            // Update last_login timestamp
            try (PreparedStatement updateStmt = conn.prepareStatement(updateLoginSql)) {
                updateStmt.setInt(1, userId);
                updateStmt.executeUpdate();
            } catch (SQLException ex) {
                System.err.println("Notice: Could not update last_login timestamp: " + ex.getMessage());
            }

            // Prevent session fixation: invalidate any existing session before creating a fresh one
            HttpSession oldSession = request.getSession(false);
            if (oldSession != null) {
                oldSession.invalidate();
            }

            // Create new authenticated session
            HttpSession newSession = request.getSession(true);
            newSession.setAttribute("authenticated", Boolean.TRUE);
            newSession.setAttribute("userId", userId);
            newSession.setAttribute("username", dbUsername);
            newSession.setAttribute("email", email);
            newSession.setAttribute("fullName", fullName);
            newSession.setAttribute("role", role != null ? role : "DOCTOR");
            newSession.setMaxInactiveInterval(30 * 60); // 30 minutes session timeout

            response.sendRedirect(request.getContextPath() + "/dashboard.jsp");

        } catch (SQLException e) {
            System.err.println("Database error during login: " + e.getMessage());
            request.setAttribute("errorMessage", "A system database error occurred. Please contact administrator.");
            request.getRequestDispatcher("/login.jsp").forward(request, response);
        }
    }
}
