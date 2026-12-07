import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/PredictionHistoryServlet")
public class PredictionHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        processRequest(request, response);
    }

    private void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {

        String patientId = request.getParameter("patientId");
        if (patientId == null || patientId.trim().isEmpty()) {
            request.setAttribute("errorMessage", "Error: Patient ID is required to view history.");
            request.setAttribute("patientId", "");
            request.setAttribute("historyList", new ArrayList<Map<String, Object>>());
            request.getRequestDispatcher("/history.jsp").forward(request, response);
            return;
        }

        patientId = patientId.trim();
        request.setAttribute("patientId", patientId);

        List<Map<String, Object>> historyList = new ArrayList<>();
        String sql = "SELECT prediction_id, patient_id, cyp2c9, vkorc1, metabolism, sensitivity, " +
                     "f1, f2, f3, rule_risk, ml_risk, ml_probabilities, combined_risk, consensus_status, " +
                     "prediction_timestamp " +
                     "FROM prediction_history WHERE patient_id = ? " +
                     "ORDER BY prediction_timestamp DESC, prediction_id DESC;";

        try (Connection conn = DatabaseConnection.getConnection()) {
            if (conn == null) {
                request.setAttribute("errorMessage", "Error: Database connection could not be established.");
            } else {
                try (PreparedStatement stmt = conn.prepareStatement(sql)) {
                    stmt.setString(1, patientId);
                    try (ResultSet rs = stmt.executeQuery()) {
                        while (rs.next()) {
                            Map<String, Object> record = new HashMap<>();
                            record.put("prediction_id", rs.getInt("prediction_id"));
                            record.put("patient_id", rs.getString("patient_id"));
                            record.put("cyp2c9", rs.getString("cyp2c9"));
                            record.put("vkorc1", rs.getString("vkorc1"));
                            record.put("metabolism", rs.getString("metabolism"));
                            record.put("sensitivity", rs.getString("sensitivity"));
                            record.put("f1", rs.getInt("f1"));
                            record.put("f2", rs.getInt("f2"));
                            record.put("f3", rs.getInt("f3"));
                            record.put("rule_risk", rs.getString("rule_risk"));
                            record.put("ml_risk", rs.getString("ml_risk"));
                            record.put("ml_probabilities", rs.getString("ml_probabilities"));
                            record.put("combined_risk", rs.getString("combined_risk"));
                            record.put("consensus_status", rs.getString("consensus_status"));
                            
                            Timestamp ts = rs.getTimestamp("prediction_timestamp");
                            record.put("prediction_timestamp", ts != null ? ts.toString() : "N/A");

                            historyList.add(record);
                        }
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error querying prediction_history: " + e.getMessage());
            request.setAttribute("errorMessage", "Database query error: Unable to retrieve prediction history.");
        }

        request.setAttribute("historyList", historyList);
        RequestDispatcher dispatcher = request.getRequestDispatcher("/history.jsp");
        dispatcher.forward(request, response);
    }
}
