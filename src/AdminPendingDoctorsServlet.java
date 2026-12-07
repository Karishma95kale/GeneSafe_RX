import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * Servlet for admins to view pending doctor registrations.
 * URL: /admin/pendingDoctors
 */
@WebServlet("/admin/pendingDoctors")
public class AdminPendingDoctorsServlet extends HttpServlet {
    private static final long serialVersionUID = 1L;

    public static class DoctorInfo {
        public int userId;
        public String username;
        public String email;
        public String fullName;
    }

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("authenticated"))
                || !"ADMIN".equals(session.getAttribute("role"))) {
            response.sendRedirect(request.getContextPath() + "/login.jsp");
            return;
        }

        List<DoctorInfo> pending = new ArrayList<>();
        String sql = "SELECT user_id, username, email, full_name FROM users WHERE role='DOCTOR' AND is_active=FALSE";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                DoctorInfo d = new DoctorInfo();
                d.userId = rs.getInt("user_id");
                d.username = rs.getString("username");
                d.email = rs.getString("email");
                d.fullName = rs.getString("full_name");
                pending.add(d);
            }
        } catch (SQLException e) {
            e.printStackTrace();
            request.setAttribute("errorMessage", "Database error while fetching pending doctors.");
        }
        request.setAttribute("pendingDoctors", pending);
        request.getRequestDispatcher("/admin/pending.jsp").forward(request, response);
    }
}
