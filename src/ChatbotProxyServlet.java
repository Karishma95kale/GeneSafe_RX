import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

// JSON handling library (Gson). Add gson-2.10.1.jar to the lib folder and include it in the classpath.
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.logging.Logger;
import java.util.logging.Level;
import java.util.Date;

import com.google.gson.Gson;
import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonElement;
import java.util.*;

/**
 * Proxy servlet that forwards user messages to Google's Gemini LLM and returns the response.
 * The API key must be provided via the environment variable GEMINI_API_KEY.
 * If the key is missing, a JSON error response is returned.
 *
 * This servlet does NOT expose the API key to the client and handles HTTP/HTTPS communication securely.
 */
@WebServlet("/chatbot")
public class ChatbotProxyServlet extends HttpServlet {
    private static final Logger logger = Logger.getLogger(ChatbotProxyServlet.class.getName());
    private static final AtomicBoolean geminiCalled = new AtomicBoolean(false);

    private static final long serialVersionUID = 1L;
    private static final String GEMINI_ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";
    private static final String[] GEMINI_MODELS = {
        "gemini-3-flash-preview",
        "gemini-3.5-flash-lite",
        "gemini-3.1-flash-lite",
        "gemini-flash-lite-latest",
        "gemini-3.8-flash"
    };
    private static final Gson gson = new Gson();

    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        request.setCharacterEncoding("UTF-8");
        response.setContentType("application/json;charset=UTF-8");

        // Authentication check
        HttpSession session = request.getSession(false);
        if (session == null || !Boolean.TRUE.equals(session.getAttribute("authenticated"))) {
            // Log blocked request without sensitive data
            logBlockedRequest(request);
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write("{\"error\":\"unauthorized\"}");
            return;
        }

        String apiKey = System.getenv("GEMINI_API_KEY");
        if (apiKey == null || apiKey.isBlank()) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write("{\"error\":\"Gemini API not configured. Set GEMINI_API_KEY environment variable.\"}");
            return;
        }

        // Read the JSON payload from the client (expects {"message":"..."})
        StringBuilder sb = new StringBuilder();
        try (BufferedReader reader = request.getReader()) {
            String line;
            while ((line = reader.readLine()) != null) {
                sb.append(line);
            }
        }
        String clientPayload = sb.toString();
        // Parse JSON payload using Gson
        JsonObject jsonObj;
        try {
            jsonObj = JsonParser.parseString(clientPayload).getAsJsonObject();
        } catch (Exception e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(Map.of("error", "Malformed JSON payload.")));
            return;
        }
        // Determine action
        String action = jsonObj.has("action") ? jsonObj.get("action").getAsString() : null;
        if ("explainPrediction".equalsIgnoreCase(action)) {
            handleExplainPrediction(jsonObj, request, response, apiKey);
            return;
        }
        // Default chatbot expects 'message'
        if (!jsonObj.has("message")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().write(gson.toJson(Map.of("error", "Invalid request payload. Expected key 'message'.")));
            return;
        }
        String userMessage = jsonObj.get("message").getAsString();

        // Safety guard: block prohibited medication dosing queries
        if (isBlocked(userMessage)) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(Map.of(
                "choices", List.of(
                    Map.of("message", Map.of("content", "I'm sorry, but I cannot provide dosage recommendations or treatment advice. Please consult a qualified healthcare professional."))
                ))));
            return;
        }

        String requestJson = buildGeminiRequest(
                "You are an educational academic prototype using synthetic data. Do NOT provide medication doses, treatment plans, or any clinical recommendations. Provide only educational information about pharmacogenomics and the GeneSafeRx workflow. Always format your answer clearly for a new user using short section headings and concise bullet points instead of long paragraphs. Use simple, plain-language explanations in every point.",
                userMessage);
        forwardToGemini(requestJson, apiKey, response);
    }

    /** Builds a Gemini generateContent JSON request with system instruction and user prompt. */
    private String buildGeminiRequest(String systemPrompt, String userPrompt) {
        JsonObject systemInstruction = new JsonObject();
        systemInstruction.addProperty("role", "model");
        JsonArray sysParts = new JsonArray();
        JsonObject sysPart = new JsonObject();
        sysPart.addProperty("text", systemPrompt);
        sysParts.add(sysPart);
        systemInstruction.add("parts", sysParts);

        JsonObject userContent = new JsonObject();
        userContent.addProperty("role", "user");
        JsonArray userParts = new JsonArray();
        JsonObject userPart = new JsonObject();
        userPart.addProperty("text", userPrompt);
        userParts.add(userPart);
        userContent.add("parts", userParts);

        JsonArray contents = new JsonArray();
        contents.add(systemInstruction);
        contents.add(userContent);

        JsonObject requestObj = new JsonObject();
        requestObj.add("contents", contents);
        return requestObj.toString();
    }

    /**
     * Forwards the request payload to Gemini, automatically falling back across
     * configured Flash models on transient capacity, timeout, or 404/429/5xx errors.
     */
    private void forwardToGemini(String requestJson, String apiKey, HttpServletResponse response) throws IOException {
        geminiCalled.set(true);
        int lastStatus = HttpServletResponse.SC_INTERNAL_SERVER_ERROR;
        String lastBody = null;
        Exception lastException = null;

        for (String model : GEMINI_MODELS) {
            try {
                String endpoint = String.format(GEMINI_ENDPOINT, model);
                URL url = new URL(endpoint);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("POST");
                conn.setRequestProperty("Content-Type", "application/json");
                conn.setRequestProperty("x-goog-api-key", apiKey);
                conn.setDoOutput(true);
                conn.setConnectTimeout(10000);
                conn.setReadTimeout(20000);

                try (OutputStream os = conn.getOutputStream()) {
                    os.write(requestJson.getBytes("UTF-8"));
                }

                int status = conn.getResponseCode();
                java.io.InputStream stream = status >= 200 && status < 300 ? conn.getInputStream() : conn.getErrorStream();
                StringBuilder respBuilder = new StringBuilder();
                if (stream != null) {
                    try (BufferedReader br = new BufferedReader(new InputStreamReader(stream, "UTF-8"))) {
                        String line;
                        while ((line = br.readLine()) != null) {
                            respBuilder.append(line);
                        }
                    }
                }
                String rawResp = respBuilder.toString();

                if (status >= 200 && status < 300) {
                    String replyText = extractGeminiReply(rawResp);
                    JsonObject outObj = new JsonObject();
                    JsonArray choices = new JsonArray();
                    JsonObject choice = new JsonObject();
                    JsonObject message = new JsonObject();
                    message.addProperty("content", replyText);
                    choice.add("message", message);
                    choices.add(choice);
                    outObj.add("choices", choices);
                    response.setStatus(status);
                    response.getWriter().write(gson.toJson(outObj));
                    return;
                }

                lastStatus = status;
                lastBody = rawResp;
                lastException = null;

                if (status == 404 || status == 429 || status >= 500) {
                    logger.log(Level.WARNING, "Gemini model {0} returned HTTP {1}; trying fallback model.",
                            new Object[]{model, status});
                    continue;
                }

                // Non-retryable client error (e.g. 400/401/403)
                response.setStatus(status);
                response.getWriter().write(rawResp);
                return;
            } catch (Exception ex) {
                lastException = ex;
                logger.log(Level.WARNING, "Gemini call failed for model {0}: {1}; trying fallback model.",
                        new Object[]{model, ex.getMessage()});
            }
        }

        if (lastBody != null && !lastBody.isBlank()) {
            response.setStatus(lastStatus);
            response.getWriter().write(lastBody);
        } else {
            String msg = lastException != null && lastException.getMessage() != null
                    ? lastException.getMessage() : "All Gemini models failed.";
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.getWriter().write("{\"error\":\"Chatbot proxy error: " + escapeJson(msg) + "\"}");
        }
    }

    /** Simple extraction of the value for the key "message" from a flat JSON string. */
    private String extractMessage(String json) {
        // This is a lightweight parser; assumes no escaped quotes inside the message.
        String marker = "\"message\":";
        int idx = json.indexOf(marker);
        if (idx == -1) return null;
        int start = json.indexOf('"', idx + marker.length());
        if (start == -1) return null;
        int end = json.indexOf('"', start + 1);
        if (end == -1) return null;
        return json.substring(start + 1, end);
    }

    /** Extract reply text from Gemini generateContent response.
      * Handles candidates[].content.parts[].text and joins multiple parts with newlines.
      * Returns empty string on malformed or missing data, never null.
      */
/**
 * Extract reply text from Gemini generateContent response.
 * Handles candidates[].content.parts[].text and joins multiple parts with newlines.
 * Returns empty string on malformed or missing data, never null.
 */
private String extractGeminiReply(String rawResp) {
    try {
        JsonObject obj = JsonParser.parseString(rawResp).getAsJsonObject();
        JsonArray candidates = obj.has("candidates") && obj.get("candidates").isJsonArray()
                ? obj.getAsJsonArray("candidates") : new JsonArray();
        List<String> texts = new ArrayList<>();
        for (JsonElement candElem : candidates) {
            JsonObject candObj = candElem.getAsJsonObject();
            if (candObj.has("content")) {
                JsonObject content = candObj.getAsJsonObject("content");
                if (content.has("parts") && content.get("parts").isJsonArray()) {
                    JsonArray parts = content.getAsJsonArray("parts");
                    for (JsonElement partElem : parts) {
                        JsonObject partObj = partElem.getAsJsonObject();
                        if (partObj.has("text")) {
                            texts.add(partObj.get("text").getAsString());
                        }
                    }
                }
            }
        }
        if (texts.isEmpty()) {
            return "";
        }
        return String.join("\n", texts);
    } catch (Exception e) {
        // malformed JSON or unexpected structure
        return "";
    }
}

    /**
     * Logs a blocked request without recording any sensitive payload.
     */
    private void logBlockedRequest(HttpServletRequest req) {
        try {
            String msg = String.format("Blocked request at %s, URI: %s", new Date(), req.getRequestURI());
            logger.log(Level.WARNING, msg);
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to log blocked request", e);
        }
    }

    /** Escape double quotes and backslashes for safe JSON embedding. */
    private String escapeJson(String s) {
        return s.replace("\\", "\\\\").replace("\"", "\\\"");
    }
    // Safety guard helper to detect prohibited medication dosing queries
    private boolean isBlocked(String msg) {
        if (msg == null) return false;
        String lower = msg.toLowerCase();
        // Direct warfarin dosage queries
        if (lower.contains("warfarin") && (lower.contains("dose") || lower.contains("dosage") || lower.contains("adjust") || lower.contains("prescribe") || lower.contains("treatment"))) {
            return true;
        }
        // Generic medication dosing queries
        if ((lower.contains("dose") || lower.contains("dosage") || lower.contains("prescribe") || lower.contains("prescription") || lower.contains("adjust") || lower.contains("treatment"))
                && (lower.contains("medication") || lower.contains("drug") || lower.contains("pharmacogenomics") || lower.contains("gene") || lower.contains("medicine"))) {
            return true;
        }
        // Personalized medication regimen requests (e.g., personal, my, individualized, for me) combined with medication/drug/regimen keywords
        if ((lower.contains("personal") || lower.contains("my") || lower.contains("individualized") || lower.contains("for me"))
                && (lower.contains("medication") || lower.contains("drug") || lower.contains("medicine") || lower.contains("regimen"))) {
            return true;
        }
        return false;
    }

    /** Validates risk labels emitted by RiskCalculator, MLClient, and RiskServlet. */
    private static boolean isValidRiskLabel(String field, String upperVal) {
        if (upperVal.matches("HIGH|MODERATE|LOW|SAFE")) {
            return true;
        }
        return "mlRisk".equals(field)
                && upperVal.matches("UNKNOWN|N/A(?:\\s*\\([^)]*\\))?");
    }

    /**
     * Handles the "explainPrediction" action by validating required prediction fields and
     * invoking Gemini to generate an explanation. The response format matches the normal
     * chatbot JSON structure.
     */
    private void handleExplainPrediction(JsonObject jsonObj, HttpServletRequest request,
                                          HttpServletResponse response, String apiKey) throws IOException {
        // Required prediction fields
        String[] required = {"cyp2c9Interpretation", "vkorc1Interpretation", "f1", "f2", "f3",
                "ruleRisk", "mlRisk", "hybridRisk", "consensusStatus"};
        for (String f : required) {
            if (!jsonObj.has(f) || jsonObj.get(f).isJsonNull()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(Map.of("error", "Missing or null field: " + f)));
                return;
            }
        }
        // Validate risk label values:
        // ruleRisk and hybridRisk support HIGH, MODERATE, LOW, and SAFE (ClassifyRisk returns SAFE);
        // mlRisk also supports UNKNOWN and N/A (ML API Unavailable) when the ML service is offline.
        String[] riskFields = {"ruleRisk", "mlRisk", "hybridRisk"};
        for (String rf : riskFields) {
            if (!jsonObj.get(rf).isJsonPrimitive()) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(Map.of("error", "Invalid risk label type for " + rf)));
                return;
            }
            String val = jsonObj.get(rf).getAsString().trim().toUpperCase();
            if (!isValidRiskLabel(rf, val)) {
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                response.getWriter().write(gson.toJson(Map.of("error", "Invalid risk label for " + rf + ": " + val)));
                return;
            }
        }
        // Safety guard: block prohibited content before Gemini request
        if (isBlocked(jsonObj.toString())) {
            response.setStatus(HttpServletResponse.SC_OK);
            response.getWriter().write(gson.toJson(Map.of(
                "choices", List.of(
                    Map.of("message", Map.of("content", "I'm sorry, but I cannot provide dosage recommendations or treatment advice. Please consult a qualified healthcare professional."))
                ))));
            return;
        }
        JsonObject predData = new JsonObject();
        for (String f : required) {
            predData.add(f, jsonObj.get(f));
        }
        String requestJson = buildGeminiRequest(
                "You are an educational academic prototype. Explain the given prediction results in simple, beginner-friendly language without providing medical advice or modifying risk values. Always structure your response with short headings and concise bullet points instead of long paragraphs, covering: 1) Quick Summary, 2) What the Gene Results Mean (CYP2C9 and VKORC1), 3) Risk Scores (f1, f2, f3) & Model Comparison (Rule vs ML vs Hybrid), and 4) Important Prototype Note.",
                "Prediction data: " + predData.toString());
        forwardToGemini(requestJson, apiKey, response);
    }


}

