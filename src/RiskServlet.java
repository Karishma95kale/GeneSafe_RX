import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.*;

import javax.servlet.ServletException;
import javax.servlet.RequestDispatcher;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

@WebServlet("/predict")
public class RiskServlet extends HttpServlet {

    protected void doPost(
            HttpServletRequest request,
            HttpServletResponse response)
            throws ServletException, IOException {

        try {
            String patientId = request.getParameter("patientId");
            if (patientId == null || patientId.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Error: Patient ID is required.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }
            patientId = patientId.trim();

            CSVLoader loader = new CSVLoader();

            // Path resolution for servlet context data files
            String basePath = getServletContext().getRealPath("/data/");
            if (basePath == null || !new File(basePath).exists()) {
                File webcontentData = new File("webcontent/data/");
                if (webcontentData.exists()) {
                    basePath = "webcontent/data/";
                } else {
                    basePath = "data/";
                }
                System.err.println("Warning: Servlet data path not found, using fallback: " + basePath);
            }
            if (!basePath.endsWith("/") && !basePath.endsWith("\\")) {
                basePath += "/";
            }
            System.out.println("Using data basePath: " + basePath);

            // 1. Load Patients & Find matching patientId
            List<Patient> patients = loader.loadPatients(basePath + "patients_project.csv");
            Patient targetPatient = null;
            for (Patient p : patients) {
                if (p.getPatientId().equalsIgnoreCase(patientId)) {
                    targetPatient = p;
                    break;
                }
            }

            if (targetPatient == null) {
                request.setAttribute("errorMessage", "Error: Patient ID '" + patientId + "' not found in database.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            // 2. Validate Drug (Warfarin only)
            if (targetPatient.getDrug() == null || !targetPatient.getDrug().equalsIgnoreCase("Warfarin")) {
                request.setAttribute("errorMessage", "Error: Unsupported drug '" + targetPatient.getDrug() + "'. GeneSafeRx supports Warfarin only.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            // 3. Extract & Validate Genotypes against genotype_rules.csv
            String cyp2c9 = targetPatient.getCyp2c9();
            String vkorc1 = targetPatient.getVkorc1();

            if (cyp2c9 == null || cyp2c9.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Error: CYP2C9 genotype is missing for patient '" + patientId + "'.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            if (vkorc1 == null || vkorc1.trim().isEmpty()) {
                request.setAttribute("errorMessage", "Error: VKORC1 genotype is missing for patient '" + patientId + "'.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            Map<String, String> genotypeMap = loader.loadGenotypeRules(basePath + "genotype_rules.csv");
            RuleEngine engine = new RuleEngine();

            String metabolism = engine.getMeaning(genotypeMap, "CYP2C9", cyp2c9);
            if (metabolism == null) {
                request.setAttribute("errorMessage", "Error: Unsupported CYP2C9 genotype '" + cyp2c9 + "' for patient '" + patientId + "'.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            String sensitivity = engine.getMeaning(genotypeMap, "VKORC1", vkorc1);
            if (sensitivity == null) {
                request.setAttribute("errorMessage", "Error: Unsupported VKORC1 genotype '" + vkorc1 + "' for patient '" + patientId + "'.");
                request.getRequestDispatcher("/result.jsp").forward(request, response);
                return;
            }

            // 4. Rule Engine Calculation
            Map<String, Integer> weightMap = loader.loadRiskWeights(basePath + "risk_weights.csv");

            int f1 = RiskCalculator.calculateF1(metabolism, sensitivity);
            int f2 = RiskCalculator.calculateF2(weightMap, metabolism, sensitivity);
            int f3 = RiskCalculator.calculateF3(metabolism, sensitivity);
            String ruleRisk = RiskCalculator.classifyRisk(f2, f3);

            // 5. ML Feature Encoding & Python API Query
            Map<String, Object> featureMap = MLFeatureEncoder.createFeatureMap(targetPatient, metabolism, sensitivity);
            String mlApiUrl = System.getenv("ML_API_URL");
            if (mlApiUrl == null || mlApiUrl.trim().isEmpty()) {
                mlApiUrl = "http://127.0.0.1:8000/predict";
            }
            MLClient mlClient = new MLClient(mlApiUrl.trim());
            MLClient.MLResult mlResult = mlClient.predict(featureMap);

            String mlRisk;
            String mlProbabilitiesStr;
            String mlRiskForCalc;

            if (mlResult.isSuccess()) {
                mlRisk = mlResult.getRiskLevel();
                mlProbabilitiesStr = mlResult.getProbabilities() != null ? mlResult.getProbabilities().toString() : "N/A";
                mlRiskForCalc = mlRisk;
            } else {
                mlRisk = "N/A (ML API Unavailable)";
                mlProbabilitiesStr = "ML API Unavailable";
                mlRiskForCalc = "UNKNOWN";
            }

            // 6. Combined Risk Calculation
            String combinedRisk = RiskCalculator.calculateCombinedRisk(ruleRisk, mlRiskForCalc);
            String consensusStatus = RiskCalculator.getConsensusStatus(ruleRisk, mlRiskForCalc);

            // 6b. Save Prediction History to MySQL
            try (Connection conn = DatabaseConnection.getConnection()) {
                if (conn != null) {
                    String insertSql = "INSERT INTO prediction_history " +
                        "(patient_id, cyp2c9, vkorc1, metabolism, sensitivity, f1, f2, f3, rule_risk, ml_risk, ml_probabilities, combined_risk, consensus_status) " +
                        "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?);";
                    try (PreparedStatement stmt = conn.prepareStatement(insertSql)) {
                        stmt.setString(1, targetPatient.getPatientId());
                        stmt.setString(2, cyp2c9);
                        stmt.setString(3, vkorc1);
                        stmt.setString(4, metabolism);
                        stmt.setString(5, sensitivity);
                        stmt.setInt(6, f1);
                        stmt.setInt(7, f2);
                        stmt.setInt(8, f3);
                        stmt.setString(9, ruleRisk);
                        stmt.setString(10, mlRisk);
                        stmt.setString(11, mlProbabilitiesStr);
                        stmt.setString(12, combinedRisk);
                        stmt.setString(13, consensusStatus);
                        stmt.executeUpdate();
                    }
                }
            } catch (Exception dbEx) {
                System.err.println("Warning: Could not save prediction history to MySQL: " + dbEx.getMessage());
            }

            // 7. Set Attributes & Forward to JSP
            request.setAttribute("patientId", targetPatient.getPatientId());
            request.setAttribute("patientName", targetPatient.getPatientName());
            request.setAttribute("age", targetPatient.getAge());
            request.setAttribute("gender", targetPatient.getGender());
            request.setAttribute("weight", targetPatient.getWeight());
            request.setAttribute("drug", targetPatient.getDrug());
            request.setAttribute("cyp2c9", cyp2c9);
            request.setAttribute("vkorc1", vkorc1);
            request.setAttribute("metabolism", metabolism);
            request.setAttribute("sensitivity", sensitivity);
            request.setAttribute("f1", f1);
            request.setAttribute("f2", f2);
            request.setAttribute("f3", f3);
            request.setAttribute("riskScore", f2);
            request.setAttribute("riskLevel", ruleRisk);
            request.setAttribute("ruleRisk", ruleRisk);
            request.setAttribute("mlRisk", mlRisk);
            request.setAttribute("mlProbabilities", mlProbabilitiesStr);
            request.setAttribute("combinedRisk", combinedRisk);
            request.setAttribute("consensusStatus", consensusStatus);

            RequestDispatcher dispatcher = request.getRequestDispatcher("/result.jsp");
            dispatcher.forward(request, response);

        } catch (Exception e) {
            System.err.println("Servlet error: " + e.getMessage());
            e.printStackTrace();
            response.getWriter().println("Error processing request: " + e.getMessage());
        }
    }
}
