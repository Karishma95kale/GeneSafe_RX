import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class Test6FallbackRunner {

    public static void main(String[] args) {
        System.out.println("--- TEST 6: ML FALLBACK (PA135312263 with FastAPI Stopped) ---");
        try {
            Step6EndToEndTest.MockRequest req = new Step6EndToEndTest.MockRequest("PA135312263");
            Step6EndToEndTest.MockResponse resp = new Step6EndToEndTest.MockResponse();
            Step6EndToEndTest.MockServletConfig config = new Step6EndToEndTest.MockServletConfig();

            RiskServlet riskServlet = new RiskServlet();
            riskServlet.init(config);
            riskServlet.doPost(req, resp);

            System.out.println("Forward Target: " + resp.getForwardPath());
            System.out.println("Rule Risk: " + req.getAttribute("ruleRisk"));
            System.out.println("ML Risk: " + req.getAttribute("mlRisk"));
            System.out.println("ML Probabilities: " + req.getAttribute("mlProbabilities"));
            System.out.println("Combined Risk: " + req.getAttribute("combinedRisk"));
            System.out.println("Consensus Status: " + req.getAttribute("consensusStatus"));

            // Check database contents for this prediction
            String sql = "SELECT ml_risk, ml_probabilities, combined_risk, consensus_status FROM prediction_history WHERE patient_id = 'PA135312263' ORDER BY prediction_id DESC LIMIT 1;";
            try (Connection conn = DatabaseConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement(sql);
                 ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    System.out.println("Saved DB Record:");
                    System.out.println("  DB ML Risk: " + rs.getString("ml_risk"));
                    System.out.println("  DB ML Probabilities: " + rs.getString("ml_probabilities"));
                    System.out.println("  DB Combined Risk: " + rs.getString("combined_risk"));
                    System.out.println("  DB Consensus Status: " + rs.getString("consensus_status"));

                    if ("N/A (ML API Unavailable)".equals(rs.getString("ml_risk")) &&
                        "ML API Unavailable".equals(rs.getString("ml_probabilities"))) {
                        System.out.println("TEST 6 RESULT: PASS\n");
                    } else {
                        System.out.println("TEST 6 RESULT: FAIL\n");
                    }
                } else {
                    System.out.println("TEST 6 RESULT: FAIL (Record not saved to DB)\n");
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
