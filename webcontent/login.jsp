<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Doctor Login — GeneSafeRx</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/design-system.css">
    <style>
        body {
            min-height: 100vh;
            display: flex;
            flex-direction: column;
            background: linear-gradient(180deg, #F5F8FA 0%, #E9EFF4 100%);
        }
        .login-wrapper {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 3rem 1.5rem;
        }
        .login-box {
            width: 100%;
            max-width: 460px;
        }
        .back-link {
            display: inline-flex;
            align-items: center;
            gap: 0.5rem;
            color: var(--color-text-secondary);
            font-size: 0.88rem;
            font-weight: 500;
            margin-bottom: 1.5rem;
            transition: color 0.2s;
        }
        .back-link:hover {
            color: var(--color-teal);
        }
        .login-card {
            background-color: var(--color-white);
            border: 1px solid var(--color-border);
            border-radius: var(--radius-lg);
            padding: 2.5rem;
            box-shadow: 0 10px 25px -5px rgba(16, 40, 58, 0.08), 0 8px 10px -6px rgba(16, 40, 58, 0.04);
        }
        .login-header {
            text-align: center;
            margin-bottom: 2rem;
        }
        .login-badge {
            width: 52px;
            height: 52px;
            background: linear-gradient(135deg, var(--color-teal), var(--color-navy));
            border-radius: var(--radius-md);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.6rem;
            margin: 0 auto 1rem;
            color: var(--color-white);
            box-shadow: 0 4px 12px rgba(8, 127, 112, 0.25);
        }
        .login-title {
            font-size: 1.5rem;
            font-weight: 700;
            color: var(--color-navy);
            letter-spacing: -0.02em;
            margin-bottom: 0.35rem;
        }
        .login-subtitle {
            font-size: 0.9rem;
            color: var(--color-text-secondary);
        }
        .btn-full {
            width: 100%;
            padding: 0.85rem;
            font-size: 1rem;
            margin-top: 0.75rem;
        }
        .login-footer-note {
            text-align: center;
            margin-top: 1.5rem;
            font-size: 0.82rem;
            color: var(--color-text-muted);
            line-height: 1.45;
        }
    </style>
</head>
<body>

    <!-- Simple Top Bar -->
    <nav style="padding: 1.25rem 2rem; background: var(--color-white); border-bottom: 1px solid var(--color-border);">
        <div style="max-width: 1200px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between;">
            <a href="landing.html" class="brand">
                <div class="brand-icon">🧬</div>
                <div>
                    <span class="brand-title">GeneSafeRx</span>
                    <span class="brand-subtitle">Clinical Portal</span>
                </div>
            </a>
            <a href="landing.html" class="nav-link" style="font-size: 0.9rem;">
                Back to Public Site →
            </a>
        </div>
    </nav>

    <!-- Main Content -->
    <main class="login-wrapper">
        <div class="login-box">

            <a href="landing.html" class="back-link">
                ← Return to Public Landing Page
            </a>

            <div class="login-card">
                <div class="login-header">
                    <div class="login-badge">👨‍⚕️</div>
                    <h1 class="login-title">Doctor Portal Login</h1>
                    <p class="login-subtitle">
                        Authenticate with authorized medical credentials
                    </p>
                </div>

                <% 
                    String errorMessage = (String) request.getAttribute("errorMessage");
                    if (errorMessage != null && !errorMessage.trim().isEmpty()) { 
                %>
                    <div class="alert alert-error" role="alert">
                        <span style="font-size: 1.1rem; line-height: 1;">⚠️</span>
                        <div><%= errorMessage %></div>
                    </div>
                <% } %>

                <% 
                    String logoutMsg = request.getParameter("logout");
                    if ("true".equalsIgnoreCase(logoutMsg)) { 
                %>
                    <div class="alert alert-success" role="alert">
                        <span style="font-size: 1.1rem; line-height: 1;">✓</span>
                        <div>You have been safely logged out. Session terminated.</div>
                    </div>
                <% } %>

                <form action="login" method="POST" autocomplete="off">
                    <div class="form-group">
                        <label for="username" class="form-label">Practitioner Username</label>
                        <input 
                            type="text" 
                            id="username" 
                            name="username" 
                            class="form-input" 
                            placeholder="e.g. dr_smith" 
                            required 
                            autofocus
                            autocomplete="username"
                        >
                    </div>

                    <div class="form-group">
                        <label for="password" class="form-label">Password</label>
                        <input 
                            type="password" 
                            id="password" 
                            name="password" 
                            class="form-input" 
                            placeholder="Enter password" 
                            required
                            autocomplete="current-password"
                        >
                    </div>

                    <button type="submit" class="btn btn-teal btn-full">
                        Secure Doctor Sign In
                    </button>
                </form>
                <p class="text-center" style="margin-top:0.75rem;">
                    <a href="register.jsp" class="link btn-link">New Doctor? Register Here</a>
                </p>

                <p class="login-footer-note">
                    Account access is restricted to verified healthcare practitioners and researchers.
                    Sessions automatically expire after 30 minutes of inactivity.
                </p>
            </div>

            <!-- Disclaimer -->
            <div class="disclaimer-card" style="margin-top: 1.25rem;">
                <div class="disclaimer-icon">⚠️</div>
                <div class="disclaimer-content">
                    <h4>Research Prototype</h4>
                    <p>This login provides access to an academic decision-support prototype. Not for autonomous prescribing.</p>
                </div>
            </div>

        </div>
    </main>

    <!-- Footer -->
    <footer style="text-align: center; padding: 1.5rem; font-size: 0.8rem; color: var(--color-text-muted); border-top: 1px solid var(--color-border); background: var(--color-white);">
        GeneSafeRx © 2026 • Academic Pharmacogenomics Research System • Tomcat 9 / Servlet API 3.0
    </footer>
    <link rel="stylesheet" href="css/chatbot.css?v=3">
    <script src="js/chatbot.js?v=3"></script>

</body>
</html>
