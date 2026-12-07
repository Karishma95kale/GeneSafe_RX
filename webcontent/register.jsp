<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Doctor Registration — GeneSafeRx</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/design-system.css">
    <style>
        body { min-height: 100vh; display: flex; flex-direction: column; background: linear-gradient(180deg, #F5F8FA 0%, #E9EFF4 100%); }
        .register-wrapper { flex: 1; display: flex; align-items: center; justify-content: center; padding: 3rem 1.5rem; }
        .register-box { width: 100%; max-width: 460px; }
        .register-card { background-color: var(--color-white); border: 1px solid var(--color-border); border-radius: var(--radius-lg); padding: 2.5rem; box-shadow: 0 10px 25px -5px rgba(16,40,58,0.08), 0 8px 10px -6px rgba(16,40,58,0.04); }
        .register-header { text-align: center; margin-bottom: 2rem; }
        .register-title { font-size: 1.5rem; font-weight: 700; color: var(--color-navy); margin-bottom: 0.35rem; }
        .btn-full { width: 100%; padding: 0.85rem; font-size: 1rem; margin-top: 0.75rem; }
    </style>
</head>
<body>
    <nav style="padding: 1.25rem 2rem; background: var(--color-white); border-bottom: 1px solid var(--color-border);">
        <div style="max-width: 1200px; margin: 0 auto; display: flex; align-items: center; justify-content: space-between;">
            <a href="landing.html" class="brand">
                <div class="brand-icon">🧬</div>
                <div>
                    <span class="brand-title">GeneSafeRx</span>
                    <span class="brand-subtitle">Clinical Portal</span>
                </div>
            </a>
            <a href="login.jsp" class="nav-link" style="font-size: 0.9rem;">Back to Login →</a>
        </div>
    </nav>

    <main class="register-wrapper">
        <div class="register-box">
            <div class="register-card">
                <div class="register-header">
                    <div class="login-badge" style="background: linear-gradient(135deg, var(--color-teal), var(--color-navy)); border-radius: var(--radius-md); width:52px; height:52px; margin:0 auto 1rem; display:flex; align-items:center; justify-content:center; color:#fff; font-size:1.6rem; box-shadow:0 4px 12px rgba(8,127,112,0.25);">👩‍⚕️</div>
                    <h1 class="register-title">Doctor Registration</h1>
                    <p class="login-subtitle">Create a new practitioner account (pending approval)</p>
                </div>

                <% String errorMessage = (String) request.getAttribute("errorMessage");
                   if (errorMessage != null && !errorMessage.trim().isEmpty()) { %>
                    <div class="alert alert-error" role="alert" style="margin-bottom:1rem;">
                        <span style="font-size:1.1rem; line-height:1;">⚠️</span>
                        <div><%= errorMessage %></div>
                    </div>
                <% } %>

                <form action="registerDoctor" method="POST" autocomplete="off">
                    <div class="form-group">
                        <label for="fullName" class="form-label">Full Name</label>
                        <input type="text" id="fullName" name="fullName" class="form-input" placeholder="Dr. Jane Smith, MD" required>
                    </div>
                    <div class="form-group">
                        <label for="degree" class="form-label">Degree</label>
                        <input type="text" id="degree" name="degree" class="form-input" placeholder="MD, PhD" required>
                    </div>
                    <div class="form-group">
                        <label for="specialization" class="form-label">Specialization</label>
                        <input type="text" id="specialization" name="specialization" class="form-input" placeholder="Oncology" required>
                    </div>
                    <div class="form-group">
                        <label for="email" class="form-label">Email Address</label>
                        <input type="email" id="email" name="email" class="form-input" placeholder="doctor@example.com" required>
                    </div>
                    <div class="form-group">
                        <label for="phone" class="form-label">Phone Number</label>
                        <input type="tel" id="phone" name="phone" class="form-input" placeholder="+1-555-123-4567" required>
                    </div>
                    <div class="form-group">
                        <label for="username" class="form-label">Practitioner Username</label>
                        <input type="text" id="username" name="username" class="form-input" placeholder="dr_smith" required>
                    </div>
                    <div class="form-group">
                        <label for="password" class="form-label">Password</label>
                        <input type="password" id="password" name="password" class="form-input" placeholder="Enter password" required autocomplete="new-password">
                    </div>
                    <div class="form-group">
                        <label for="confirmPassword" class="form-label">Confirm Password</label>
                        <input type="password" id="confirmPassword" name="confirmPassword" class="form-input" placeholder="Re‑enter password" required autocomplete="new-password">
                    </div>
                    <button type="submit" class="btn btn-teal btn-full">Create Doctor Account</button>
                </form>

                <p class="login-footer-note" style="margin-top:1.5rem; text-align:center; font-size:0.82rem; color:var(--color-text-muted);">
                    After registration, an admin will activate your account before you can log in.
                </p>
            </div>
        </div>
    </main>

    <footer style="text-align:center; padding:1.5rem; font-size:0.8rem; color:var(--color-text-muted); border-top:1px solid var(--color-border); background:var(--color-white);">
        GeneSafeRx © 2026 • Academic Pharmacogenomics Research System • Tomcat 9 / Servlet API 3.0
    </footer>
    </footer>
    <link rel="stylesheet" href="css/chatbot.css?v=3">
    <script src="js/chatbot.js?v=3"></script>
    </body>
</html>
