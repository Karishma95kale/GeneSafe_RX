import java.io.PrintWriter;
import java.io.StringWriter;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Map;

import javax.servlet.RequestDispatcher;
import javax.servlet.ServletConfig;
import javax.servlet.ServletContext;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

public class Step6EndToEndTest {

    public static void main(String[] args) {
        System.out.println("==================================================");
        System.out.println("   STEP 6D + 6E + 6F MYSQL INTEGRATION END-TO-END TEST");
        System.out.println("==================================================\n");

        try {
            // Clean prediction_history table before testing
            try (Connection conn = DatabaseConnection.getConnection();
                 Statement stmt = conn.createStatement()) {
                stmt.executeUpdate("DELETE FROM prediction_history;");
                System.out.println("Initial state: Cleaned prediction_history table.\n");
            }

            // TEST 1 — VALID PREDICTION (PA135312261)
            System.out.println("--- TEST 1: VALID PREDICTION (PA135312261) ---");
            MockRequest req1 = new MockRequest("PA135312261");
            MockResponse resp1 = new MockResponse();
            MockServletConfig config = new MockServletConfig();

            RiskServlet riskServlet = new RiskServlet();
            riskServlet.init(config);
            riskServlet.doPost(req1, resp1);

            System.out.println("Forward Target: " + resp1.getForwardPath());
            System.out.println("Combined Risk: " + req1.getAttribute("combinedRisk"));
            System.out.println("Consensus Status: " + req1.getAttribute("consensusStatus"));
            System.out.println("Rule Risk: " + req1.getAttribute("ruleRisk"));
            System.out.println("ML Risk: " + req1.getAttribute("mlRisk"));
            System.out.println("ML Probabilities: " + req1.getAttribute("mlProbabilities"));

            int count1 = getHistoryCountForPatient("PA135312261");
            System.out.println("History records for PA135312261 in MySQL: " + count1);
            if (count1 == 1 && "HIGH".equals(req1.getAttribute("combinedRisk"))) {
                System.out.println("TEST 1 RESULT: PASS\n");
            } else {
                System.out.println("TEST 1 RESULT: FAIL\n");
            }

            // TEST 2 — HISTORY PAGE RETRIEVAL (PA135312261)
            System.out.println("--- TEST 2: HISTORY PAGE (PA135312261) ---");
            MockRequest req2 = new MockRequest("PA135312261");
            MockResponse resp2 = new MockResponse();

            PredictionHistoryServlet historyServlet = new PredictionHistoryServlet();
            historyServlet.init(config);
            historyServlet.doGet(req2, resp2);

            System.out.println("Forward Target: " + resp2.getForwardPath());
            java.util.List<?> historyList2 = (java.util.List<?>) req2.getAttribute("historyList");
            System.out.println("Retrieved History Count: " + (historyList2 != null ? historyList2.size() : 0));
            if (historyList2 != null && historyList2.size() == 1 && "/history.jsp".equals(resp2.getForwardPath())) {
                System.out.println("TEST 2 RESULT: PASS\n");
            } else {
                System.out.println("TEST 2 RESULT: FAIL\n");
            }

            // TEST 3 — MULTIPLE PREDICTIONS (PA135312261 second prediction)
            System.out.println("--- TEST 3: MULTIPLE PREDICTIONS (PA135312261) ---");
            MockRequest req3 = new MockRequest("PA135312261");
            MockResponse resp3 = new MockResponse();
            riskServlet.doPost(req3, resp3);

            int count3 = getHistoryCountForPatient("PA135312261");
            System.out.println("History records for PA135312261 after 2nd run: " + count3);

            // Retrieve history to verify order
            MockRequest req3b = new MockRequest("PA135312261");
            MockResponse resp3b = new MockResponse();
            historyServlet.doGet(req3b, resp3b);
            java.util.List<?> historyList3 = (java.util.List<?>) req3b.getAttribute("historyList");
            System.out.println("Retrieved History List Size: " + (historyList3 != null ? historyList3.size() : 0));

            if (count3 == 2 && historyList3 != null && historyList3.size() == 2) {
                System.out.println("TEST 3 RESULT: PASS\n");
            } else {
                System.out.println("TEST 3 RESULT: FAIL\n");
            }

            // TEST 4 — PATIENT WITH NO HISTORY (PA135312262)
            System.out.println("--- TEST 4: PATIENT WITH NO HISTORY (PA135312262) ---");
            MockRequest req4 = new MockRequest("PA135312262");
            MockResponse resp4 = new MockResponse();
            historyServlet.doGet(req4, resp4);

            java.util.List<?> historyList4 = (java.util.List<?>) req4.getAttribute("historyList");
            System.out.println("Retrieved History Count for PA135312262: " + (historyList4 != null ? historyList4.size() : 0));
            if (historyList4 != null && historyList4.isEmpty()) {
                System.out.println("TEST 4 RESULT: PASS\n");
            } else {
                System.out.println("TEST 4 RESULT: FAIL\n");
            }

            // TEST 5 — INVALID PATIENT (INVALID_ID_999)
            System.out.println("--- TEST 5: INVALID PATIENT (INVALID_ID_999) ---");
            MockRequest req5 = new MockRequest("INVALID_ID_999");
            MockResponse resp5 = new MockResponse();
            riskServlet.doPost(req5, resp5);

            String errorMsg5 = (String) req5.getAttribute("errorMessage");
            int count5 = getHistoryCountForPatient("INVALID_ID_999");
            System.out.println("Error message: " + errorMsg5);
            System.out.println("History records created for INVALID_ID_999: " + count5);
            if (errorMsg5 != null && errorMsg5.contains("not found") && count5 == 0) {
                System.out.println("TEST 5 RESULT: PASS\n");
            } else {
                System.out.println("TEST 5 RESULT: FAIL\n");
            }

            System.out.println("==================================================");
            System.out.println("   END-TO-END TESTS 1 THRU 5 COMPLETE");
            System.out.println("==================================================");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static int getHistoryCountForPatient(String patientId) {
        String sql = "SELECT COUNT(*) FROM prediction_history WHERE patient_id = ?;";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, patientId);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return -1;
    }

    // --- Mock Classes for Servlet Execution ---
    static class MockRequest implements HttpServletRequest {
        private final Map<String, Object> attributes = new HashMap<>();
        private final String patientId;

        public MockRequest(String patientId) {
            this.patientId = patientId;
        }

        @Override public String getParameter(String name) {
            if ("patientId".equals(name)) return patientId;
            return null;
        }

        @Override public Object getAttribute(String name) { return attributes.get(name); }
        @Override public Enumeration<String> getAttributeNames() { return Collections.enumeration(attributes.keySet()); }
        @Override public void setAttribute(String name, Object o) { attributes.put(name, o); }
        @Override public RequestDispatcher getRequestDispatcher(String path) { return new MockDispatcher(path); }

        @Override public String getRealPath(String path) { return "data/"; }
        @Override public String getAuthType() { return null; }
        @Override public javax.servlet.http.Cookie[] getCookies() { return new javax.servlet.http.Cookie[0]; }
        @Override public long getDateHeader(String name) { return 0; }
        @Override public String getHeader(String name) { return null; }
        @Override public Enumeration<String> getHeaders(String name) { return Collections.emptyEnumeration(); }
        @Override public Enumeration<String> getHeaderNames() { return Collections.emptyEnumeration(); }
        @Override public int getIntHeader(String name) { return 0; }
        @Override public String getMethod() { return "POST"; }
        @Override public String getPathInfo() { return null; }
        @Override public String getPathTranslated() { return null; }
        @Override public String getContextPath() { return ""; }
        @Override public String getQueryString() { return null; }
        @Override public String getRemoteUser() { return null; }
        @Override public boolean isUserInRole(String role) { return false; }
        @Override public java.security.Principal getUserPrincipal() { return null; }
        @Override public String getRequestedSessionId() { return null; }
        @Override public String getRequestURI() { return "/predict"; }
        @Override public StringBuffer getRequestURL() { return new StringBuffer("http://localhost/predict"); }
        @Override public String getServletPath() { return "/predict"; }
        @Override public javax.servlet.http.HttpSession getSession(boolean create) { return null; }
        @Override public javax.servlet.http.HttpSession getSession() { return null; }
        @Override public String changeSessionId() { return null; }
        @Override public boolean isRequestedSessionIdValid() { return false; }
        @Override public boolean isRequestedSessionIdFromCookie() { return false; }
        @Override public boolean isRequestedSessionIdFromURL() { return false; }
        @Override public boolean isRequestedSessionIdFromUrl() { return false; }
        @Override public boolean authenticate(HttpServletResponse response) { return false; }
        @Override public void login(String username, String password) {}
        @Override public void logout() {}
        @Override public java.util.Collection<javax.servlet.http.Part> getParts() { return null; }
        @Override public javax.servlet.http.Part getPart(String name) { return null; }
        @Override public <T extends javax.servlet.http.HttpUpgradeHandler> T upgrade(Class<T> handlerClass) { return null; }
        @Override public String getCharacterEncoding() { return "UTF-8"; }
        @Override public void setCharacterEncoding(String env) {}
        @Override public int getContentLength() { return 0; }
        @Override public long getContentLengthLong() { return 0; }
        @Override public String getContentType() { return null; }
        @Override public javax.servlet.ServletInputStream getInputStream() { return null; }
        @Override public Enumeration<String> getParameterNames() { return Collections.enumeration(Collections.singleton("patientId")); }
        @Override public String[] getParameterValues(String name) { return new String[]{patientId}; }
        @Override public Map<String, String[]> getParameterMap() { return Collections.singletonMap("patientId", new String[]{patientId}); }
        @Override public String getProtocol() { return "HTTP/1.1"; }
        @Override public String getScheme() { return "http"; }
        @Override public String getServerName() { return "localhost"; }
        @Override public int getServerPort() { return 8080; }
        @Override public java.io.BufferedReader getReader() { return null; }
        @Override public String getRemoteAddr() { return "127.0.0.1"; }
        @Override public String getRemoteHost() { return "localhost"; }
        @Override public void removeAttribute(String name) { attributes.remove(name); }
        @Override public java.util.Locale getLocale() { return java.util.Locale.getDefault(); }
        @Override public Enumeration<java.util.Locale> getLocales() { return Collections.enumeration(Collections.singleton(java.util.Locale.getDefault())); }
        @Override public boolean isSecure() { return false; }
        @Override public int getRemotePort() { return 0; }
        @Override public String getLocalName() { return "localhost"; }
        @Override public String getLocalAddr() { return "127.0.0.1"; }
        @Override public int getLocalPort() { return 8080; }
        @Override public ServletContext getServletContext() { return new MockServletContext(); }
        @Override public javax.servlet.AsyncContext startAsync() { return null; }
        @Override public javax.servlet.AsyncContext startAsync(ServletRequest req, ServletResponse res) { return null; }
        @Override public boolean isAsyncStarted() { return false; }
        @Override public boolean isAsyncSupported() { return false; }
        @Override public javax.servlet.AsyncContext getAsyncContext() { return null; }
        @Override public javax.servlet.DispatcherType getDispatcherType() { return javax.servlet.DispatcherType.REQUEST; }
    }

    static class MockResponse implements HttpServletResponse {
        private final StringWriter writer = new StringWriter();
        private String forwardPath;

        public String getForwardPath() { return forwardPath; }
        public void setForwardPath(String path) { this.forwardPath = path; }

        @Override public PrintWriter getWriter() { return new PrintWriter(writer); }
        @Override public void addCookie(javax.servlet.http.Cookie cookie) {}
        @Override public boolean containsHeader(String name) { return false; }
        @Override public String encodeURL(String url) { return url; }
        @Override public String encodeRedirectURL(String url) { return url; }
        @Override public String encodeUrl(String url) { return url; }
        @Override public String encodeRedirectUrl(String url) { return url; }
        @Override public void sendError(int sc, String msg) {}
        @Override public void sendError(int sc) {}
        @Override public void sendRedirect(String location) {}
        @Override public void setDateHeader(String name, long date) {}
        @Override public void addDateHeader(String name, long date) {}
        @Override public void setHeader(String name, String value) {}
        @Override public void addHeader(String name, String value) {}
        @Override public void setIntHeader(String name, int value) {}
        @Override public void addIntHeader(String name, int value) {}
        @Override public void setStatus(int sc) {}
        @Override public void setStatus(int sc, String sm) {}
        @Override public int getStatus() { return 200; }
        @Override public String getHeader(String name) { return null; }
        @Override public java.util.Collection<String> getHeaders(String name) { return Collections.emptyList(); }
        @Override public java.util.Collection<String> getHeaderNames() { return Collections.emptyList(); }
        @Override public String getCharacterEncoding() { return "UTF-8"; }
        @Override public String getContentType() { return "text/html"; }
        @Override public javax.servlet.ServletOutputStream getOutputStream() { return null; }
        @Override public void setCharacterEncoding(String charset) {}
        @Override public void setContentLength(int len) {}
        @Override public void setContentLengthLong(long len) {}
        @Override public void setContentType(String type) {}
        @Override public void setBufferSize(int size) {}
        @Override public int getBufferSize() { return 0; }
        @Override public void flushBuffer() {}
        @Override public void resetBuffer() {}
        @Override public boolean isCommitted() { return false; }
        @Override public void reset() {}
        @Override public void setLocale(java.util.Locale loc) {}
        @Override public java.util.Locale getLocale() { return java.util.Locale.getDefault(); }
    }

    static class MockDispatcher implements RequestDispatcher {
        private final String path;
        public MockDispatcher(String path) { this.path = path; }
        @Override public void forward(ServletRequest request, ServletResponse response) {
            if (response instanceof MockResponse) {
                ((MockResponse) response).setForwardPath(path);
            }
        }
        @Override public void include(ServletRequest request, ServletResponse response) {}
    }

    static class MockServletConfig implements ServletConfig {
        @Override public String getServletName() { return "MockServlet"; }
        @Override public ServletContext getServletContext() { return new MockServletContext(); }
        @Override public String getInitParameter(String name) { return null; }
        @Override public Enumeration<String> getInitParameterNames() { return Collections.emptyEnumeration(); }
    }

    static class MockServletContext implements ServletContext {
        @Override public String getRealPath(String path) { return "data/"; }
        @Override public String getContextPath() { return ""; }
        @Override public ServletContext getContext(String uripath) { return null; }
        @Override public int getMajorVersion() { return 3; }
        @Override public int getMinorVersion() { return 0; }
        @Override public int getEffectiveMajorVersion() { return 3; }
        @Override public int getEffectiveMinorVersion() { return 0; }
        @Override public String getMimeType(String file) { return null; }
        @Override public java.util.Set<String> getResourcePaths(String path) { return null; }
        @Override public java.net.URL getResource(String path) { return null; }
        @Override public java.io.InputStream getResourceAsStream(String path) { return null; }
        @Override public RequestDispatcher getRequestDispatcher(String path) { return new MockDispatcher(path); }
        @Override public RequestDispatcher getNamedDispatcher(String name) { return null; }
        @Override public javax.servlet.Servlet getServlet(String name) { return null; }
        @Override public Enumeration<javax.servlet.Servlet> getServlets() { return Collections.emptyEnumeration(); }
        @Override public Enumeration<String> getServletNames() { return Collections.emptyEnumeration(); }
        @Override public void log(String msg) { System.out.println("LOG: " + msg); }
        @Override public void log(Exception exception, String msg) {}
        @Override public void log(String message, Throwable throwable) {}
        @Override public String getServerInfo() { return "MockServer/1.0"; }
        @Override public String getInitParameter(String name) { return null; }
        @Override public Enumeration<String> getInitParameterNames() { return Collections.emptyEnumeration(); }
        @Override public boolean setInitParameter(String name, String value) { return false; }
        @Override public Object getAttribute(String name) { return null; }
        @Override public Enumeration<String> getAttributeNames() { return Collections.emptyEnumeration(); }
        @Override public void setAttribute(String name, Object object) {}
        @Override public void removeAttribute(String name) {}
        @Override public String getServletContextName() { return "MockContext"; }
        @Override public javax.servlet.ServletRegistration.Dynamic addServlet(String servletName, String className) { return null; }
        @Override public javax.servlet.ServletRegistration.Dynamic addServlet(String servletName, javax.servlet.Servlet servlet) { return null; }
        @Override public javax.servlet.ServletRegistration.Dynamic addServlet(String servletName, Class<? extends javax.servlet.Servlet> servletClass) { return null; }
        @Override public <T extends javax.servlet.Servlet> T createServlet(Class<T> clazz) { return null; }
        @Override public javax.servlet.ServletRegistration getServletRegistration(String servletName) { return null; }
        @Override public Map<String, ? extends javax.servlet.ServletRegistration> getServletRegistrations() { return null; }
        @Override public javax.servlet.FilterRegistration.Dynamic addFilter(String filterName, String className) { return null; }
        @Override public javax.servlet.FilterRegistration.Dynamic addFilter(String filterName, javax.servlet.Filter filter) { return null; }
        @Override public javax.servlet.FilterRegistration.Dynamic addFilter(String filterName, Class<? extends javax.servlet.Filter> filterClass) { return null; }
        @Override public <T extends javax.servlet.Filter> T createFilter(Class<T> clazz) { return null; }
        @Override public javax.servlet.FilterRegistration getFilterRegistration(String filterName) { return null; }
        @Override public Map<String, ? extends javax.servlet.FilterRegistration> getFilterRegistrations() { return null; }
        @Override public javax.servlet.SessionCookieConfig getSessionCookieConfig() { return null; }
        @Override public void setSessionTrackingModes(java.util.Set<javax.servlet.SessionTrackingMode> sessionTrackingModes) {}
        @Override public java.util.Set<javax.servlet.SessionTrackingMode> getDefaultSessionTrackingModes() { return null; }
        @Override public java.util.Set<javax.servlet.SessionTrackingMode> getEffectiveSessionTrackingModes() { return null; }
        @Override public void addListener(String className) {}
        @Override public <T extends java.util.EventListener> void addListener(T t) {}
        @Override public void addListener(Class<? extends java.util.EventListener> listenerClass) {}
        @Override public <T extends java.util.EventListener> T createListener(Class<T> clazz) { return null; }
        @Override public javax.servlet.descriptor.JspConfigDescriptor getJspConfigDescriptor() { return null; }
        @Override public ClassLoader getClassLoader() { return getClass().getClassLoader(); }
        @Override public void declareRoles(String... roleNames) {}
        @Override public String getVirtualServerName() { return "localhost"; }
        public String getRequestCharacterEncoding() { return "UTF-8"; }
        public String getResponseCharacterEncoding() { return "UTF-8"; }
        public void setRequestCharacterEncoding(String encoding) {}
        public void setResponseCharacterEncoding(String encoding) {}
        public int getSessionTimeout() { return 0; }
        public void setSessionTimeout(int timeout) {}
        public javax.servlet.ServletRegistration.Dynamic addJspFile(String jspName, String jspFile) { return null; }
    }
}
