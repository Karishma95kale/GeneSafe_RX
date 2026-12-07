import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.util.*;

import javax.servlet.*;
import javax.servlet.http.*;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Automated Test Suite for GeneSafeRx:
 * Verifies Part 2 Design System and Part 3 Doctor Authentication & Pipeline Integrity.
 */
public class AuthAndRegressionTestSuite {

    private static int testsRun = 0;
    private static int testsPassed = 0;
    private static int testsFailed = 0;

    public static void main(String[] args) {
        System.out.println("================================================================================");
        System.out.println("   GeneSafeRx — Phase 5 Verification Test Suite (Auth & Pipeline Regression)");
        System.out.println("================================================================================\n");

        // Section A: Security & Cryptography
        testBCryptLoadingAndVerification();
        testPasswordNonExposure();

        // Section B: Route & Authentication Filter Protection
        testAuthenticationFilterUnauthenticatedRoutes();
        testAuthenticationFilterPublicRoutes();
        testAuthenticationFilterAuthenticatedRoutes();

        // Section C: Logout & Session Invalidation
        testLogoutSessionLifecycle();

        // Section D: LoginServlet Input Validation
        testLoginServletInputValidation();

        // Section E: ML & Rule-Engine Pipeline Regression (Phase 4 Preservation)
        testCSVLoading();
        testGenotypeRulesAndRuleEngine();
        testRiskCalculatorF1F2F3();
        testMLFeatureEncoderSixFeatures();
        testCombinedRiskConsensusLogic();

        System.out.println("\n================================================================================");
        System.out.println("TEST RUN SUMMARY:");
        System.out.println("  Total Tests Run:    " + testsRun);
        System.out.println("  Tests Passed:       " + testsPassed);
        System.out.println("  Tests Failed:       " + testsFailed);
        System.out.println("================================================================================");

        if (testsFailed > 0) {
            System.exit(1);
        }
    }

    private static void assertTrue(String testName, boolean condition, String details) {
        testsRun++;
        if (condition) {
            testsPassed++;
            System.out.println("  [PASS] " + testName + (details != null ? " (" + details + ")" : ""));
        } else {
            testsFailed++;
            System.err.println("  [FAIL] " + testName + (details != null ? " (" + details + ")" : ""));
        }
    }

    // =========================================================================
    // SECTION A: SECURITY & CRYPTOGRAPHY
    // =========================================================================
    private static void testBCryptLoadingAndVerification() {
        System.out.println("--- 1. Cryptography: BCrypt Hashing & Verification ---");
        String plainPassword = "SecretDoctorPassword123!";
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(12));

        assertTrue("BCrypt hash generated", hash != null && hash.startsWith("$2a$12$"), "Hash prefix matches cost 12");
        assertTrue("Valid password verifies", BCrypt.checkpw(plainPassword, hash), "Password verified against hash");
        assertTrue("Invalid password rejected", !BCrypt.checkpw("WrongPassword", hash), "Wrong password safely rejected");
    }

    private static void testPasswordNonExposure() {
        System.out.println("\n--- 2. Security: Password Non-Exposure ---");
        String plainPassword = "SensitivePassword2026";
        String hash = BCrypt.hashpw(plainPassword, BCrypt.gensalt(10));

        assertTrue("Hash does not contain plaintext", !hash.contains(plainPassword), "Plaintext never in stored hash");
        assertTrue("Hash length is secure", hash.length() >= 60, "Standard 60-char BCrypt output");
    }

    // =========================================================================
    // SECTION B: ROUTE & AUTHENTICATION FILTER PROTECTION
    // =========================================================================
    private static void testAuthenticationFilterUnauthenticatedRoutes() {
        System.out.println("\n--- 3. AuthenticationFilter: Direct Unauthenticated Access Protection ---");
        AuthenticationFilter filter = new AuthenticationFilter();

        String[] protectedRoutes = {
            "/dashboard.jsp",
            "/index.html",
            "/index.jsp",
            "/predict",
            "/result.jsp",
            "/history.jsp",
            "/PredictionHistoryServlet"
        };

        for (String route : protectedRoutes) {
            SuiteMockRequest req = new SuiteMockRequest(route, null);
            SuiteMockResponse resp = new SuiteMockResponse();
            SuiteMockFilterChain chain = new SuiteMockFilterChain();

            try {
                filter.doFilter(req, resp, chain);
                boolean redirectedToLogin = resp.redirectUrl != null && resp.redirectUrl.endsWith("/login.jsp");
                boolean chainBlocked = !chain.chainExecuted;
                assertTrue("Unauthenticated access to " + route + " blocked",
                    redirectedToLogin && chainBlocked,
                    "Redirected to: " + resp.redirectUrl);
            } catch (Exception e) {
                assertTrue("Unauthenticated access to " + route, false, "Exception: " + e.getMessage());
            }
        }
    }

    private static void testAuthenticationFilterPublicRoutes() {
        System.out.println("\n--- 4. AuthenticationFilter: Public Access Allowed ---");
        AuthenticationFilter filter = new AuthenticationFilter();

        String[] publicRoutes = {
            "/landing.html",
            "/",
            "/login.jsp",
            "/login",
            "/logout",
            "/css/design-system.css"
        };

        for (String route : publicRoutes) {
            SuiteMockRequest req = new SuiteMockRequest(route, null);
            SuiteMockResponse resp = new SuiteMockResponse();
            SuiteMockFilterChain chain = new SuiteMockFilterChain();

            try {
                filter.doFilter(req, resp, chain);
                assertTrue("Public access allowed to " + route,
                    chain.chainExecuted && resp.redirectUrl == null,
                    "Allowed through filter");
            } catch (Exception e) {
                assertTrue("Public access to " + route, false, "Exception: " + e.getMessage());
            }
        }
    }

    private static void testAuthenticationFilterAuthenticatedRoutes() {
        System.out.println("\n--- 5. AuthenticationFilter: Authenticated Doctor Access Allowed ---");
        AuthenticationFilter filter = new AuthenticationFilter();

        SuiteMockSession session = new SuiteMockSession();
        session.setAttribute("authenticated", Boolean.TRUE);
        session.setAttribute("username", "dr_smith");
        session.setAttribute("role", "DOCTOR");

        String[] protectedRoutes = {
            "/dashboard.jsp",
            "/index.html",
            "/predict",
            "/result.jsp",
            "/history.jsp",
            "/PredictionHistoryServlet"
        };

        for (String route : protectedRoutes) {
            SuiteMockRequest req = new SuiteMockRequest(route, session);
            SuiteMockResponse resp = new SuiteMockResponse();
            SuiteMockFilterChain chain = new SuiteMockFilterChain();

            try {
                filter.doFilter(req, resp, chain);
                assertTrue("Authenticated access to " + route,
                    chain.chainExecuted && resp.redirectUrl == null,
                    "Successfully authorized");
            } catch (Exception e) {
                assertTrue("Authenticated access to " + route, false, "Exception: " + e.getMessage());
            }
        }
    }

    // =========================================================================
    // SECTION C: LOGOUT & SESSION INVALIDATION
    // =========================================================================
    private static void testLogoutSessionLifecycle() {
        System.out.println("\n--- 6. Logout & Session Invalidation ---");
        LogoutServlet logoutServlet = new LogoutServlet();

        SuiteMockSession session = new SuiteMockSession();
        session.setAttribute("authenticated", Boolean.TRUE);
        session.setAttribute("username", "dr_smith");

        SuiteMockRequest req = new SuiteMockRequest("/logout", session);
        SuiteMockResponse resp = new SuiteMockResponse();

        try {
            logoutServlet.doGet(req, resp);
            assertTrue("Logout invalidates session", session.isInvalidated(), "Session marked invalidated");
            assertTrue("Logout redirects with confirmation",
                resp.redirectUrl != null && resp.redirectUrl.contains("logout=true"),
                "Redirect target: " + resp.redirectUrl);

            // Verify subsequent access with invalidated session fails
            SuiteMockRequest afterLogoutReq = new SuiteMockRequest("/dashboard.jsp", null);
            SuiteMockResponse afterLogoutResp = new SuiteMockResponse();
            SuiteMockFilterChain chain = new SuiteMockFilterChain();
            new AuthenticationFilter().doFilter(afterLogoutReq, afterLogoutResp, chain);

            assertTrue("Post-logout access to /dashboard.jsp redirected to login",
                afterLogoutResp.redirectUrl != null && afterLogoutResp.redirectUrl.endsWith("/login.jsp"),
                "Secure re-authentication enforced");

        } catch (Exception e) {
            assertTrue("Logout servlet test", false, "Exception: " + e.getMessage());
        }
    }

    // =========================================================================
    // SECTION D: LOGIN SERVLET VALIDATION
    // =========================================================================
    private static void testLoginServletInputValidation() {
        System.out.println("\n--- 7. LoginServlet Input Validation & Safety ---");
        LoginServlet loginServlet = new LoginServlet();

        SuiteMockRequest req = new SuiteMockRequest("/login", null);
        req.parameters.put("username", "");
        req.parameters.put("password", "");
        SuiteMockResponse resp = new SuiteMockResponse();

        try {
            loginServlet.doPost(req, resp);
            String errorMsg = (String) req.getAttribute("errorMessage");
            assertTrue("Missing credentials handled generically",
                "Invalid username or password.".equals(errorMsg),
                "Error message: " + errorMsg);
            assertTrue("Forwarded back to login.jsp",
                "/login.jsp".equals(resp.forwardedPath),
                "Forward target: " + resp.forwardedPath);
        } catch (Exception e) {
            assertTrue("Login input validation test", false, "Exception: " + e.getMessage());
        }
    }

    // =========================================================================
    // SECTION E: PIPELINE REGRESSION TESTS (PHASE 4 PRESERVATION)
    // =========================================================================
    private static void testCSVLoading() {
        System.out.println("\n--- 8. Pipeline Regression: CSV Patient Loading ---");
        try {
            CSVLoader loader = new CSVLoader();
            String csvPath = "data/patients_project.csv";
            if (!new File(csvPath).exists()) {
                csvPath = "webcontent/data/patients_project.csv";
            }

            List<Patient> patients = loader.loadPatients(csvPath);
            assertTrue("Patients CSV loaded successfully", patients != null && !patients.isEmpty(),
                "Loaded " + (patients != null ? patients.size() : 0) + " patients");

            Patient p1 = null;
            for (Patient p : patients) {
                if ("PA135312261".equals(p.getPatientId())) {
                    p1 = p;
                    break;
                }
            }
            assertTrue("Sample patient PA135312261 found", p1 != null,
                "Found PA135312261: Age=" + (p1 != null ? p1.getAge() : "N/A"));
            if (p1 != null) {
                assertTrue("CYP2C9 genotype intact", "*1/*1".equals(p1.getCyp2c9()), "CYP2C9: " + p1.getCyp2c9());
                assertTrue("VKORC1 genotype intact", "A/G".equals(p1.getVkorc1()), "VKORC1: " + p1.getVkorc1());
                assertTrue("Drug target Warfarin", "Warfarin".equalsIgnoreCase(p1.getDrug()), "Drug: " + p1.getDrug());
            }
        } catch (Exception e) {
            assertTrue("CSV Loading error", false, e.getMessage());
        }
    }

    private static void testGenotypeRulesAndRuleEngine() {
        System.out.println("\n--- 9. Pipeline Regression: Genotype Rules & Rule Engine ---");
        try {
            CSVLoader loader = new CSVLoader();
            String rulesPath = "data/genotype_rules.csv";
            if (!new File(rulesPath).exists()) {
                rulesPath = "webcontent/data/genotype_rules.csv";
            }

            Map<String, String> rules = loader.loadGenotypeRules(rulesPath);
            assertTrue("Genotype rules loaded", rules != null && !rules.isEmpty(), "Loaded " + (rules != null ? rules.size() : 0) + " rules");

            RuleEngine engine = new RuleEngine();
            String metab1_1 = engine.getMeaning(rules, "CYP2C9", "*1/*1");
            String metab1_3 = engine.getMeaning(rules, "CYP2C9", "*1/*3");
            String metab2_3 = engine.getMeaning(rules, "CYP2C9", "*2/*3");
            String sensGG = engine.getMeaning(rules, "VKORC1", "G/G");
            String sensAG = engine.getMeaning(rules, "VKORC1", "A/G");
            String sensAA = engine.getMeaning(rules, "VKORC1", "A/A");

            assertTrue("CYP2C9 *1/*1 is Normal metabolism", "Normal metabolism".equalsIgnoreCase(metab1_1), "Metabolism: " + metab1_1);
            assertTrue("CYP2C9 *1/*3 is Slow metabolism", "Slow metabolism".equalsIgnoreCase(metab1_3), "Metabolism: " + metab1_3);
            assertTrue("CYP2C9 *2/*3 is Very slow metabolism", "Very slow metabolism".equalsIgnoreCase(metab2_3), "Metabolism: " + metab2_3);

            assertTrue("VKORC1 G/G is Normal sensitivity", "Normal sensitivity".equalsIgnoreCase(sensGG), "Sensitivity: " + sensGG);
            assertTrue("VKORC1 A/G is High sensitivity", "High sensitivity".equalsIgnoreCase(sensAG), "Sensitivity: " + sensAG);
            assertTrue("VKORC1 A/A is Very high sensitivity", "Very high sensitivity".equalsIgnoreCase(sensAA), "Sensitivity: " + sensAA);
        } catch (Exception e) {
            assertTrue("Genotype rules test error", false, e.getMessage());
        }
    }

    private static void testRiskCalculatorF1F2F3() {
        System.out.println("\n--- 10. Pipeline Regression: F1, F2, F3 Calculations ---");
        try {
            CSVLoader loader = new CSVLoader();
            String weightsPath = "data/risk_weights.csv";
            if (!new File(weightsPath).exists()) {
                weightsPath = "webcontent/data/risk_weights.csv";
            }
            Map<String, Integer> weightMap = loader.loadRiskWeights(weightsPath);

            // F1 Calculation:
            int f1Normal = RiskCalculator.calculateF1("Normal metabolism", "Normal sensitivity");
            int f1Slow = RiskCalculator.calculateF1("Slow metabolism", "High sensitivity");
            int f1VerySlow = RiskCalculator.calculateF1("Very slow metabolism", "Very high sensitivity");

            assertTrue("F1 Normal = 0 (no altered phenotypes)", f1Normal == 0, "F1: " + f1Normal);
            assertTrue("F1 Slow/High = 2", f1Slow == 2, "F1: " + f1Slow);
            assertTrue("F1 VerySlow/VeryHigh = 2", f1VerySlow == 2, "F1: " + f1VerySlow);

            // F2 Calculation (weighted score):
            int f2_low = RiskCalculator.calculateF2(weightMap, "Normal metabolism", "Normal sensitivity"); // 10 + 10 = 20
            int f2_high = RiskCalculator.calculateF2(weightMap, "Very slow metabolism", "Very high sensitivity"); // 50 + 40 = 90
            assertTrue("F2 Low score < F2 High score", f2_low < f2_high, "Low: " + f2_low + " vs High: " + f2_high);

            // F3 Calculation:
            int f3_nonHigh = RiskCalculator.calculateF3("Normal metabolism", "Normal sensitivity");
            int f3_highMetab = RiskCalculator.calculateF3("Slow metabolism", "Normal sensitivity");
            int f3_highSens = RiskCalculator.calculateF3("Normal metabolism", "High sensitivity");

            assertTrue("F3 non-high is 0", f3_nonHigh == 0, "F3: " + f3_nonHigh);
            assertTrue("F3 Slow metabolism is 1", f3_highMetab == 1, "F3: " + f3_highMetab);
            assertTrue("F3 High sensitivity is 1", f3_highSens == 1, "F3: " + f3_highSens);

            // Risk Classification:
            String classSafe = RiskCalculator.classifyRisk(f2_low, 0); // 20 -> SAFE
            String classHigh = RiskCalculator.classifyRisk(f2_high, 1); // 90 -> HIGH
            assertTrue("Safe classification", "SAFE".equalsIgnoreCase(classSafe), "Risk: " + classSafe);
            assertTrue("High classification", "HIGH".equalsIgnoreCase(classHigh), "Risk: " + classHigh);
        } catch (Exception e) {
            assertTrue("RiskCalculator test error", false, e.getMessage());
        }
    }

    private static void testMLFeatureEncoderSixFeatures() {
        System.out.println("\n--- 11. Pipeline Regression: Exactly 6 ML Features ---");
        int cypEnc = MLFeatureEncoder.encodeCyp2c9("*1/*3");
        int vkorcEnc = MLFeatureEncoder.encodeVkorc1("A/G");
        int genderEnc = MLFeatureEncoder.encodeGender("MALE");

        Patient sample = new Patient("PA135312261", "John Doe", 55, "MALE", 78.5, "Warfarin", "*1/*3", "A/G");
        Map<String, Object> featureMap = MLFeatureEncoder.createFeatureMap(sample, "Intermediate metabolism", "Moderate sensitivity");

        assertTrue("Feature map contains exactly 6 features", featureMap.size() == 6, "Feature count: " + featureMap.size());
        assertTrue("Feature cyp2c9_encoded present", featureMap.containsKey("cyp2c9_encoded"), "Value: " + featureMap.get("cyp2c9_encoded"));
        assertTrue("Feature vkorc1_encoded present", featureMap.containsKey("vkorc1_encoded"), "Value: " + featureMap.get("vkorc1_encoded"));
        assertTrue("Feature age present", featureMap.containsKey("age"), "Value: " + featureMap.get("age"));
        assertTrue("Feature gender_encoded present", featureMap.containsKey("gender_encoded"), "Value: " + featureMap.get("gender_encoded"));
        assertTrue("Feature weight present", featureMap.containsKey("weight"), "Value: " + featureMap.get("weight"));
        assertTrue("Feature f1 present", featureMap.containsKey("f1"), "Value: " + featureMap.get("f1"));
    }

    private static void testCombinedRiskConsensusLogic() {
        System.out.println("\n--- 12. Pipeline Regression: Consensus & Decision Logic ---");
        // RuleRisk = "HIGH", MLRisk = "HIGH" -> Combined = "HIGH", Consensus = "Full Agreement"
        String combinedAgree = RiskCalculator.calculateCombinedRisk("HIGH", "HIGH");
        String consensusAgree = RiskCalculator.getConsensusStatus("HIGH", "HIGH");
        assertTrue("Agreement yields HIGH", "HIGH".equals(combinedAgree), "Combined: " + combinedAgree);
        assertTrue("Consensus status Full Agreement", consensusAgree.contains("Agree") || consensusAgree.contains("Concordant"), "Status: " + consensusAgree);

        // ML Unavailable fallback:
        String combinedFallback = RiskCalculator.calculateCombinedRisk("MODERATE", "UNKNOWN");
        assertTrue("ML unavailable falls back to rule risk", "MODERATE".equals(combinedFallback), "Combined fallback: " + combinedFallback);
    }

    // =========================================================================
    // MOCK SERVLET CLASSES
    // =========================================================================
    static class SuiteMockSession implements HttpSession {
        private final Map<String, Object> attributes = new HashMap<>();
        private boolean invalidated = false;

        public Object getAttribute(String name) { return attributes.get(name); }
        public void setAttribute(String name, Object value) { attributes.put(name, value); }
        public void removeAttribute(String name) { attributes.remove(name); }
        public void invalidate() { invalidated = true; attributes.clear(); }
        public boolean isInvalidated() { return invalidated; }
        public long getCreationTime() { return 0; }
        public String getId() { return "suite-session-id"; }
        public long getLastAccessedTime() { return 0; }
        public ServletContext getServletContext() { return null; }
        public void setMaxInactiveInterval(int interval) {}
        public int getMaxInactiveInterval() { return 1800; }
        public HttpSessionContext getSessionContext() { return null; }
        public Object getValue(String name) { return getAttribute(name); }
        public String[] getValueNames() { return attributes.keySet().toArray(new String[0]); }
        public void putValue(String name, Object value) { setAttribute(name, value); }
        public void removeValue(String name) { removeAttribute(name); }
        public Enumeration<String> getAttributeNames() { return Collections.enumeration(attributes.keySet()); }
        public boolean isNew() { return false; }
    }

    static class SuiteMockRequest implements HttpServletRequest {
        String uri;
        SuiteMockSession session;
        Map<String, Object> attributes = new HashMap<>();
        Map<String, String> parameters = new HashMap<>();

        SuiteMockRequest(String uri, SuiteMockSession session) {
            this.uri = uri;
            this.session = session;
        }

        public String getRequestURI() { return "/DrugResponseProject" + uri; }
        public StringBuffer getRequestURL() { return new StringBuffer("http://localhost:8080/DrugResponseProject" + uri); }
        public String getContextPath() { return "/DrugResponseProject"; }
        public HttpSession getSession(boolean create) {
            if (session != null && !session.isInvalidated()) return session;
            if (create) { session = new SuiteMockSession(); return session; }
            return null;
        }
        public HttpSession getSession() { return getSession(true); }
        public String changeSessionId() { return session != null ? session.getId() : "new-session-id"; }
        public Object getAttribute(String name) { return attributes.get(name); }
        public void setAttribute(String name, Object o) { attributes.put(name, o); }
        public String getParameter(String name) { return parameters.get(name); }
        public RequestDispatcher getRequestDispatcher(String path) {
            return new SuiteMockDispatcher(path);
        }

        // Servlet Request stubs
        public String getAuthType() { return null; }
        public Cookie[] getCookies() { return new Cookie[0]; }
        public long getDateHeader(String name) { return 0; }
        public String getHeader(String name) { return null; }
        public Enumeration<String> getHeaders(String name) { return Collections.emptyEnumeration(); }
        public Enumeration<String> getHeaderNames() { return Collections.emptyEnumeration(); }
        public int getIntHeader(String name) { return 0; }
        public String getMethod() { return "POST"; }
        public String getPathInfo() { return null; }
        public String getPathTranslated() { return null; }
        public String getQueryString() { return null; }
        public String getRemoteUser() { return null; }
        public boolean isUserInRole(String role) { return false; }
        public java.security.Principal getUserPrincipal() { return null; }
        public String getRequestedSessionId() { return null; }
        public String getServletPath() { return uri; }
        public boolean isRequestedSessionIdValid() { return true; }
        public boolean isRequestedSessionIdFromCookie() { return true; }
        public boolean isRequestedSessionIdFromURL() { return false; }
        public boolean isRequestedSessionIdFromUrl() { return false; }
        public boolean authenticate(HttpServletResponse response) { return true; }
        public void login(String username, String password) {}
        public void logout() {}
        public Collection<Part> getParts() { return Collections.emptyList(); }
        public Part getPart(String name) { return null; }
        public <T extends HttpUpgradeHandler> T upgrade(Class<T> httpUpgradeHandlerClass) { return null; }
        public Enumeration<String> getAttributeNames() { return Collections.enumeration(attributes.keySet()); }
        public String getCharacterEncoding() { return "UTF-8"; }
        public void setCharacterEncoding(String env) {}
        public int getContentLength() { return 0; }
        public long getContentLengthLong() { return 0; }
        public String getContentType() { return null; }
        public ServletInputStream getInputStream() { return null; }
        public Enumeration<String> getParameterNames() { return Collections.enumeration(parameters.keySet()); }
        public String[] getParameterValues(String name) { return new String[]{parameters.get(name)}; }
        public Map<String, String[]> getParameterMap() { return Collections.emptyMap(); }
        public String getProtocol() { return "HTTP/1.1"; }
        public String getScheme() { return "http"; }
        public String getServerName() { return "localhost"; }
        public int getServerPort() { return 8080; }
        public java.io.BufferedReader getReader() { return null; }
        public String getRemoteAddr() { return "127.0.0.1"; }
        public String getRemoteHost() { return "localhost"; }
        public void removeAttribute(String name) { attributes.remove(name); }
        public Locale getLocale() { return Locale.US; }
        public Enumeration<Locale> getLocales() { return Collections.enumeration(Collections.singleton(Locale.US)); }
        public boolean isSecure() { return false; }
        public String getRealPath(String path) { return new File(path).getAbsolutePath(); }
        public int getRemotePort() { return 12345; }
        public String getLocalName() { return "localhost"; }
        public String getLocalAddr() { return "127.0.0.1"; }
        public int getLocalPort() { return 8080; }
        public ServletContext getServletContext() { return null; }
        public AsyncContext startAsync() { return null; }
        public AsyncContext startAsync(ServletRequest req, ServletResponse resp) { return null; }
        public boolean isAsyncStarted() { return false; }
        public boolean isAsyncSupported() { return false; }
        public AsyncContext getAsyncContext() { return null; }
        public DispatcherType getDispatcherType() { return DispatcherType.REQUEST; }
    }

    static class SuiteMockResponse implements HttpServletResponse {
        String redirectUrl = null;
        String forwardedPath = null;
        Map<String, String> headers = new HashMap<>();

        public void sendRedirect(String location) { this.redirectUrl = location; }
        public void setHeader(String name, String value) { headers.put(name, value); }
        public void setDateHeader(String name, long date) { headers.put(name, String.valueOf(date)); }
        public void setContentLengthLong(long len) {}

        // Stubs
        public void addCookie(Cookie cookie) {}
        public boolean containsHeader(String name) { return headers.containsKey(name); }
        public String encodeURL(String url) { return url; }
        public String encodeRedirectURL(String url) { return url; }
        public String encodeUrl(String url) { return url; }
        public String encodeRedirectUrl(String url) { return url; }
        public void sendError(int sc, String msg) {}
        public void sendError(int sc) {}
        public void addDateHeader(String name, long date) {}
        public void addHeader(String name, String value) {}
        public void setIntHeader(String name, int value) {}
        public void addIntHeader(String name, int value) {}
        public void setStatus(int sc) {}
        public void setStatus(int sc, String sm) {}
        public int getStatus() { return 200; }
        public String getHeader(String name) { return headers.get(name); }
        public Collection<String> getHeaders(String name) { return Collections.emptyList(); }
        public Collection<String> getHeaderNames() { return headers.keySet(); }
        public String getCharacterEncoding() { return "UTF-8"; }
        public String getContentType() { return "text/html"; }
        public ServletOutputStream getOutputStream() { return null; }
        public PrintWriter getWriter() { return new PrintWriter(new StringWriter()); }
        public void setCharacterEncoding(String charset) {}
        public void setContentLength(int len) {}
        public void setContentType(String type) {}
        public void setBufferSize(int size) {}
        public int getBufferSize() { return 8192; }
        public void flushBuffer() {}
        public void resetBuffer() {}
        public boolean isCommitted() { return false; }
        public void reset() {}
        public void setLocale(Locale loc) {}
        public Locale getLocale() { return Locale.US; }
    }

    static class SuiteMockFilterChain implements FilterChain {
        boolean chainExecuted = false;
        public void doFilter(ServletRequest request, ServletResponse response) {
            chainExecuted = true;
        }
    }

    static class SuiteMockDispatcher implements RequestDispatcher {
        String path;
        SuiteMockDispatcher(String path) { this.path = path; }
        public void forward(ServletRequest request, ServletResponse response) {
            if (response instanceof SuiteMockResponse) {
                ((SuiteMockResponse) response).forwardedPath = path;
            }
        }
        public void include(ServletRequest request, ServletResponse response) {}
    }
}
