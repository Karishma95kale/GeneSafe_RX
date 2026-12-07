import java.io.IOException;

import javax.servlet.Filter;
import javax.servlet.FilterChain;
import javax.servlet.FilterConfig;
import javax.servlet.ServletException;
import javax.servlet.ServletRequest;
import javax.servlet.ServletResponse;
import javax.servlet.annotation.WebFilter;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;

/**
 * AuthenticationFilter protects sensitive clinical routes and enforces doctor login.
 * Unauthenticated requests to protected endpoints are redirected to login.jsp.
 */
@WebFilter("/*")
public class AuthenticationFilter implements Filter {

    @Override
    public void init(FilterConfig filterConfig) throws ServletException {
        // Initialization if needed
    }

    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain)
            throws IOException, ServletException {

        HttpServletRequest httpRequest = (HttpServletRequest) request;
        HttpServletResponse httpResponse = (HttpServletResponse) response;

        String uri = httpRequest.getRequestURI();
        String contextPath = httpRequest.getContextPath();
        String path = uri.substring(contextPath.length());

        // Normalize path
        if (path.isEmpty()) {
            path = "/";
        }

        // Determine if requested resource is public
        if (isPublicPath(path)) {
            chain.doFilter(request, response);
            return;
        }

        // Check if session is authenticated
        HttpSession session = httpRequest.getSession(false);
        boolean isAuthenticated = (session != null && Boolean.TRUE.equals(session.getAttribute("authenticated")));

        if (isAuthenticated) {
            // Apply cache prevention headers to sensitive clinical data
            httpResponse.setHeader("Cache-Control", "no-cache, no-store, must-revalidate");
            httpResponse.setHeader("Pragma", "no-cache");
            httpResponse.setDateHeader("Expires", 0);

            chain.doFilter(request, response);
        } else {
            // Redirect unauthenticated requests to login page
            httpResponse.sendRedirect(contextPath + "/login.jsp");
        }
    }

    /**
     * Checks if the request path matches publicly accessible resources.
     */
    private boolean isPublicPath(String path) {
        // Public landing page and root
        if (path.equals("/") || path.equals("/landing.html")) {
            return true;
        }

        // Authentication endpoints
        if (path.equals("/login.jsp") || path.equals("/login") || path.equals("/logout") || path.equals("/register.jsp") || path.equals("/registerDoctor") || path.equals("/index.html")) {
            return true;
        }

        // Static resources
        if (path.startsWith("/css/") || path.startsWith("/js/") || path.startsWith("/images/") || path.startsWith("/img/")) {
            return true;
        }

        String lower = path.toLowerCase();
        if (lower.endsWith(".css") || lower.endsWith(".js") || lower.endsWith(".png") ||
            lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".svg") ||
            lower.endsWith(".ico") || lower.endsWith(".woff") || lower.endsWith(".woff2") ||
            lower.endsWith(".ttf")) {
            return true;
        }

        return false;
    }

    @Override
    public void destroy() {
        // Cleanup if needed
    }
}
