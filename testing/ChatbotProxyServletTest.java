
import java.io.*;
import java.util.*;
import javax.servlet.http.*;
import javax.servlet.*;
import java.lang.reflect.*;

public class ChatbotProxyServletTest {
    private static HttpServletRequest emptyRequest() {
        return (HttpServletRequest) Proxy.newProxyInstance(
            HttpServletRequest.class.getClassLoader(),
            new Class<?>[] { HttpServletRequest.class },
            (proxy, method, args) -> {
                Class<?> type = method.getReturnType();
                if (type == boolean.class) return false;
                if (type == int.class) return 0;
                if (type == long.class) return 0L;
                if (type == double.class) return 0.0;
                if (type == float.class) return 0.0f;
                if (type == short.class) return (short) 0;
                if (type == byte.class) return (byte) 0;
                if (type == char.class) return (char) 0;
                return null;
            }
        );
    }

    private static HttpServletResponse emptyResponse() {
        return (HttpServletResponse) Proxy.newProxyInstance(
            HttpServletResponse.class.getClassLoader(),
            new Class<?>[] { HttpServletResponse.class },
            (proxy, method, args) -> {
                Class<?> type = method.getReturnType();
                if (type == boolean.class) return false;
                if (type == int.class) return 0;
                if (type == long.class) return 0L;
                return null;
            }
        );
    }
    // Simple stub HttpSession
    static class StubSession implements HttpSession {
        private final Map<String, Object> attrs = new HashMap<>();
        public long getCreationTime() { return 0; }
        public String getId() { return "stub"; }
        public long getLastAccessedTime() { return 0; }
        public ServletContext getServletContext() { return null; }
        public void setMaxInactiveInterval(int interval) {}
        public int getMaxInactiveInterval() { return 0; }
        public HttpSessionContext getSessionContext() { return null; }
        public Object getAttribute(String name) { return attrs.get(name); }
        public Object getValue(String name) { return getAttribute(name); }
        public Enumeration<String> getAttributeNames() { return Collections.enumeration(attrs.keySet()); }
        public String[] getValueNames() { return attrs.keySet().toArray(new String[0]); }
        public void setAttribute(String name, Object value) { attrs.put(name, value); }
        public void putValue(String name, Object value) { setAttribute(name, value); }
        public void removeAttribute(String name) { attrs.remove(name); }
        public void removeValue(String name) { removeAttribute(name); }
        public void invalidate() {}
        public boolean isNew() { return false; }
    }

    // Stub request that returns a given session and body
    static class StubRequest extends HttpServletRequestWrapper {
        private final HttpSession session;
        private final String body;
        public StubRequest(HttpServletRequest request, HttpSession session, String body) {
            super(request);
            this.session = session;
            this.body = body;
        }
        @Override
        public HttpSession getSession(boolean create) { return session; }
        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new StringReader(body));
        }
    }

    // Stub response that captures status and output
    static class StubResponse extends HttpServletResponseWrapper {
        private int status;
        private final StringWriter writer = new StringWriter();
        public StubResponse(HttpServletResponse response) { super(response); }
        @Override
        public void setStatus(int sc) { this.status = sc; }
        @Override
        public PrintWriter getWriter() { return new PrintWriter(writer); }
        public int getStatus() { return status; }
        public String getBody() { return writer.toString(); }
    }

    private static void resetGeminiFlag() throws Exception {
        Class<?> cls = Class.forName("ChatbotProxyServlet");
        Field f = cls.getDeclaredField("geminiCalled");
        f.setAccessible(true);
        java.util.concurrent.atomic.AtomicBoolean flag = (java.util.concurrent.atomic.AtomicBoolean) f.get(null);
        flag.set(false);
    }

    private static boolean getGeminiFlag() throws Exception {
        Class<?> cls = Class.forName("ChatbotProxyServlet");
        Field f = cls.getDeclaredField("geminiCalled");
        f.setAccessible(true);
        java.util.concurrent.atomic.AtomicBoolean flag = (java.util.concurrent.atomic.AtomicBoolean) f.get(null);
        return flag.get();
    }

    public static void testNoSession() throws Exception {
        resetGeminiFlag();
        HttpServletRequest dummy = new HttpServletRequestWrapper(emptyRequest());
        StubRequest req = new StubRequest(dummy, null, "{}");
        StubResponse resp = new StubResponse(new HttpServletResponseWrapper(emptyResponse()));
        new ChatbotProxyServlet().doPost(req, resp);
        assert resp.getStatus() == HttpServletResponse.SC_UNAUTHORIZED : "Expected 401";
        assert resp.getBody().contains("unauthorized") : "Expected unauthorized JSON";
        assert !getGeminiFlag() : "Gemini should not be called";
    }

    public static void testSessionFalse() throws Exception {
        resetGeminiFlag();
        StubSession session = new StubSession();
        session.setAttribute("authenticated", Boolean.FALSE);
        StubRequest req = new StubRequest(new HttpServletRequestWrapper(emptyRequest()), session, "{}");
        StubResponse resp = new StubResponse(new HttpServletResponseWrapper(emptyResponse()));
        new ChatbotProxyServlet().doPost(req, resp);
        assert resp.getStatus() == HttpServletResponse.SC_UNAUTHORIZED;
        assert resp.getBody().contains("unauthorized");
        assert !getGeminiFlag();
    }

    public static void testMissingAuthAttribute() throws Exception {
        resetGeminiFlag();
        StubSession session = new StubSession();

        StubRequest req = new StubRequest(
            new HttpServletRequestWrapper(emptyRequest()),
            session,
            "{}"
        );

        StubResponse resp = new StubResponse(
            new HttpServletResponseWrapper(emptyResponse())
        );

        new ChatbotProxyServlet().doPost(req, resp);

        assert resp.getStatus() == HttpServletResponse.SC_UNAUTHORIZED;
        assert resp.getBody().contains("unauthorized");
        assert !getGeminiFlag();
    }
    public static void testAuthenticatedMissingKey() throws Exception {
        resetGeminiFlag();
        StubSession session = new StubSession();
        session.setAttribute("authenticated", Boolean.TRUE);
        String payload = "{\"message\":\"Hello\"}";
        StubRequest req = new StubRequest(new HttpServletRequestWrapper(emptyRequest()), session, payload);
        StubResponse resp = new StubResponse(new HttpServletResponseWrapper(emptyResponse()));
        new ChatbotProxyServlet().doPost(req, resp);
        assert resp.getStatus() == HttpServletResponse.SC_BAD_REQUEST;
        assert resp.getBody().contains("Gemini API not configured");
        assert !getGeminiFlag();
    }

    public static void main(String[] args) throws Exception {
        try { testNoSession(); System.out.println("testNoSession PASSED"); } catch (AssertionError e) { System.out.println("testNoSession FAILED: " + e.getMessage()); }
        try { testSessionFalse(); System.out.println("testSessionFalse PASSED"); } catch (AssertionError e) { System.out.println("testSessionFalse FAILED: " + e.getMessage()); }
        try { testMissingAuthAttribute(); System.out.println("testMissingAuthAttribute PASSED"); } catch (AssertionError e) { System.out.println("testMissingAuthAttribute FAILED: " + e.getMessage()); }
        try { testAuthenticatedMissingKey(); System.out.println("testAuthenticatedMissingKey PASSED"); } catch (AssertionError e) { System.out.println("testAuthenticatedMissingKey FAILED: " + e.getMessage()); }
    }
}
