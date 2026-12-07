import java.io.*;
import java.net.*;
import java.util.*;

public class MLClient {

    private String apiUrl;

    public MLClient() {
        this("http://127.0.0.1:8000/predict");
    }

    public MLClient(String apiUrl) {
        this.apiUrl = apiUrl;
    }

    public static class MLResult {
        private String riskLevel;
        private Map<String, Double> probabilities;
        private boolean success;
        private String errorMessage;

        public MLResult(String riskLevel, Map<String, Double> probabilities) {
            this.riskLevel = riskLevel;
            this.probabilities = probabilities;
            this.success = true;
            this.errorMessage = null;
        }

        public MLResult(String errorMessage) {
            this.riskLevel = "UNKNOWN";
            this.probabilities = new HashMap<>();
            this.success = false;
            this.errorMessage = errorMessage;
        }

        public String getRiskLevel() { return riskLevel; }
        public Map<String, Double> getProbabilities() { return probabilities; }
        public boolean isSuccess() { return success; }
        public String getErrorMessage() { return errorMessage; }

        @Override
        public String toString() {
            if (!success) return "MLResult{Error='" + errorMessage + "'}";
            return "MLResult{riskLevel='" + riskLevel + "', probabilities=" + probabilities + "}";
        }
    }

    public MLResult predict(Map<String, Object> featureMap) {
        HttpURLConnection conn = null;
        try {
            URL url = new URL(apiUrl);
            conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("POST");
            conn.setRequestProperty("Content-Type", "application/json; utf-8");
            conn.setRequestProperty("Accept", "application/json");
            conn.setConnectTimeout(3000);
            conn.setReadTimeout(3000);
            conn.setDoOutput(true);

            // Construct JSON string manually to avoid external JSON dependency
            StringBuilder jsonInput = new StringBuilder("{");
            int count = 0;
            for (Map.Entry<String, Object> entry : featureMap.entrySet()) {
                if (count > 0) jsonInput.append(",");
                jsonInput.append("\"").append(entry.getKey()).append("\":").append(entry.getValue());
                count++;
            }
            jsonInput.append("}");

            try (OutputStream os = conn.getOutputStream()) {
                byte[] input = jsonInput.toString().getBytes("utf-8");
                os.write(input, 0, input.length);
            }

            int status = conn.getResponseCode();
            if (status != 200) {
                return new MLResult("HTTP Error Code: " + status);
            }

            try (BufferedReader br = new BufferedReader(new InputStreamReader(conn.getInputStream(), "utf-8"))) {
                StringBuilder response = new StringBuilder();
                String responseLine;
                while ((responseLine = br.readLine()) != null) {
                    response.append(responseLine.trim());
                }
                return parseJsonResponse(response.toString());
            }

        } catch (Exception e) {
            return new MLResult("ML API Offline / Unavailable: " + e.getMessage());
        } finally {
            if (conn != null) {
                conn.disconnect();
            }
        }
    }

    private MLResult parseJsonResponse(String jsonStr) {
        try {
            // Simple robust manual parsing for risk_level and probabilities
            String riskLevel = "UNKNOWN";
            Map<String, Double> probs = new LinkedHashMap<>();

            if (jsonStr.contains("\"risk_level\"")) {
                int idx = jsonStr.indexOf("\"risk_level\"");
                int start = jsonStr.indexOf(":", idx) + 1;
                int quote1 = jsonStr.indexOf("\"", start) + 1;
                int quote2 = jsonStr.indexOf("\"", quote1);
                riskLevel = jsonStr.substring(quote1, quote2);
            }

            if (jsonStr.contains("\"probabilities\"")) {
                int pIdx = jsonStr.indexOf("\"probabilities\"");
                int openBrace = jsonStr.indexOf("{", pIdx) + 1;
                int closeBrace = jsonStr.indexOf("}", openBrace);
                String pContent = jsonStr.substring(openBrace, closeBrace);

                String[] pairs = pContent.split(",");
                for (String pair : pairs) {
                    String[] kv = pair.split(":");
                    if (kv.length == 2) {
                        String k = kv[0].replace("\"", "").trim();
                        double v = Double.parseDouble(kv[1].trim());
                        probs.put(k, v);
                    }
                }
            }

            return new MLResult(riskLevel, probs);
        } catch (Exception e) {
            return new MLResult("Error parsing JSON response: " + e.getMessage());
        }
    }
}
