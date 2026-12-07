import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.SQLException;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet for admin to approve or reject a pending doctor registration.
 * URL: /admin/updateDoctorStatus
 * Expected POST parameters:
 *   - doctorId (int)
 *   - action ("approve" or "reject")
 *   - csrfToken (string) for CSRF protection
 */
@WebServlet("/admin/updateDoctorStatus")
public class AdminUpdateDoctorStatusServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        // Verify admin authentication
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("authenticated"))
                || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }
        // CSRF token verification
        String sessionToken = (String) session.getAttribute("csrfToken");
        String requestToken = request.getParameter("csrfToken");
        if (sessionToken == null || requestToken == null || !sessionToken.equals(requestToken)) {
            response.sendError(HttpServletResponse.SC_FORBIDDEN, "Invalid CSRF token");
            return;
        }

        String idParam = request.getParameter("doctorId");
        String action = request.getParameter("action");
        if (idParam == null || action == null) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Missing parameters");
            return;
        }
        int doctorId;
        try {
            doctorId = Integer.parseInt(idParam);
        } catch (NumberFormatException e) {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid doctorId");
            return;
        }
        boolean setActive;
        if ("approve".equalsIgnoreCase(action)) {
            setActive = true;
        } else if ("reject".equalsIgnoreCase(action)) {
            setActive = false;
        } else {
            response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid action");
            return;
        }

        String sql = "UPDATE users SET is_active = ? WHERE user_id = ? AND role = 'DOCTOR'";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setBoolean(1, setActive);
            stmt.setInt(2, doctorId);
            int updated = stmt.executeUpdate();
            if (updated == 0) {
                request.setAttribute("errorMessage", "Doctor not found or already processed.");
            } else {
                request.setAttribute("successMessage", setActive ? "Doctor approved." : "Doctor rejected.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Database error during status update.");
        }
        // After processing, redirect back to pending list
        response.sendRedirect(request.getContextPath() + "/admin/pendingDoctors");
    }
}
