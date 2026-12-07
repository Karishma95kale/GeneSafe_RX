<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Server-side session verification
    Boolean authenticated = (Boolean) session.getAttribute("authenticated");
    if (authenticated == null || !authenticated) {
        response.sendRedirect(request.getContextPath() + "/login.jsp");
        return;
    }
    String fullName = (String) session.getAttribute("fullName");
    String username = (String) session.getAttribute("username");
    String role = (String) session.getAttribute("role");
    if (fullName == null || fullName.trim().isEmpty()) {
        fullName = username != null ? username : "Practitioner";
    }
    if (role == null) {
        role = "DOCTOR";
    }
%>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>Patient Drug Risk Prediction — GeneSafeRx</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/design-system.css">
    <style>
        body {
            background-color: var(--color-bg);
            min-height: 100vh;
            display: flex;
            flex-direction: column;
        }
        .app-navbar {
            background: var(--color-white);
            border-bottom: 1px solid var(--color-border);
            padding: 1rem 2rem;
            display: flex;
            align-items: center;
            justify-content: space-between;
        }
        .main-content {
            flex: 1;
            display: flex;
            align-items: center;
            justify-content: center;
            padding: 3rem 1.5rem;
        }
        .predict-container {
            width: 100%;
            max-width: 620px;
        }
        .predict-card {
            background: var(--color-white);
            border: 1px solid var(--color-border);
            border-radius: var(--radius-lg);
            padding: 2.5rem;
            box-shadow: var(--shadow-card);
        }
        .predict-header {
            text-align: center;
            margin-bottom: 2rem;
        }
        .predict-icon {
            width: 50px;
            height: 50px;
            border-radius: var(--radius-md);
            background: var(--color-mint);
            color: var(--color-dark-teal);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.5rem;
            margin: 0 auto 1rem;
        }
        .predict-title {
            font-size: 1.6rem;
            font-weight: 800;
            color: var(--color-navy);
            letter-spacing: -0.02em;
            margin-bottom: 0.35rem;
        }
        .predict-subtitle {
            font-size: 0.92rem;
            color: var(--color-text-secondary);
        }
        .sample-box {
            margin-top: 1.5rem;
            padding-top: 1.25rem;
            border-top: 1px solid var(--color-border);
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 0.5rem;
        }
        .sample-label {
            font-size: 0.85rem;
            color: var(--color-text-secondary);
            font-weight: 500;
        }
        .sample-chips {
            display: flex;
            gap: 0.5rem;
        }
        .sample-chip {
            background: var(--color-bg);
            border: 1px solid var(--color-border);
            color: var(--color-teal);
            font-family: var(--font-mono);
            font-size: 0.82rem;
            padding: 0.3rem 0.65rem;
            border-radius: var(--radius-sm);
            cursor: pointer;
            transition: all 0.2s ease;
        }
        .sample-chip:hover {
            background: var(--color-mint);
            border-color: var(--color-teal);
            color: var(--color-dark-teal);
        }
        .practitioner-badge {
            display: flex;
            align-items: center;
            gap: 0.6rem;
            font-size: 0.9rem;
            color: var(--color-navy);
            font-weight: 600;
        }
    </style>
</head>
<body>

    <!-- Doctor Portal Navigation -->
    <header class="app-navbar">
        <a href="dashboard.jsp" class="brand">
            <div class="brand-icon">🧬</div>
            <div>
                <span class="brand-title">GeneSafeRx</span>
                <span class="brand-subtitle">Clinical Risk Analysis</span>
            </div>
        </a>

        <div style="display: flex; align-items: center; gap: 1.25rem;">
            <div class="practitioner-badge">
                <span>👨‍⚕️</span>
                <span>Dr. <%= fullName %></span>
                <span class="badge badge-mint" style="font-size: 0.72rem;"><%= role %></span>
            </div>
            <a href="dashboard.jsp" class="btn btn-outline-navy btn-sm">
                ← Dashboard
            </a>
            <a href="history.jsp" class="btn btn-outline-teal btn-sm">
                Prediction History
            </a>
            <a href="logout" class="btn btn-navy btn-sm">
                Sign Out
            </a>
        </div>
    </header>

    <!-- Main Form Section -->
    <main class="main-content">
        <div class="predict-container">

            <div class="predict-card">
                <div class="predict-header">
                    <div class="predict-icon">🔬</div>
                    <h1 class="predict-title">Patient Risk Prediction</h1>
                    <p class="predict-subtitle">
                        Enter a patient identifier to evaluate CYP2C9 & VKORC1 genetic response to Warfarin
                    </p>
                </div>

                <!-- PRESERVED ACTION, METHOD, AND INPUT NAME -->
                <form action="predict" method="POST" autocomplete="off">
                    <div class="form-group">
                        <label for="patientIdInput" class="form-label">Patient Identifier</label>
                        <input 
                            type="text" 
                            id="patientIdInput" 
                            name="patientId" 
                            class="form-input" 
                            placeholder="e.g. PA135312261" 
                            required 
                            autofocus
                        >
                        <div class="form-hint">
                            Must match an enrolled record in the clinical patient registry.
                        </div>
                    </div>

                    <button type="submit" class="btn btn-teal" style="width: 100%; padding: 0.85rem; font-size: 1rem;">
                        Analyze Patient Genetic Risk
                    </button>
                </form>

                <!-- Quick Sample Patient IDs -->
                <div class="sample-box">
                    <span class="sample-label">Sample Patient Records:</span>
                    <div class="sample-chips">
                        <button type="button" class="sample-chip" onclick="selectSample('PA135312261')">PA135312261</button>
                        <button type="button" class="sample-chip" onclick="selectSample('PA135312262')">PA135312262</button>
                        <button type="button" class="sample-chip" onclick="selectSample('PA135312263')">PA135312263</button>
                    </div>
                </div>
            </div>

            <!-- Disclaimer Card -->
            <div class="disclaimer-card">
                <div class="disclaimer-icon">⚠️</div>
                <div class="disclaimer-content">
                    <h4>Academic Prototype Disclaimer</h4>
                    <p>
                        This decision-support tool does not provide autonomous dosing or prescription recommendations.
                        Results must be corroborated with full clinical evaluations.
                    </p>
                </div>
            </div>

        </div>
    </main>

    <!-- Footer -->
    <footer style="text-align: center; padding: 1.5rem; font-size: 0.82rem; color: var(--color-text-muted); background: var(--color-white); border-top: 1px solid var(--color-border);">
        GeneSafeRx Pharmacogenomics Research System • Apache Tomcat 9 • Servlet API 3.0
    </footer>

    <script>
        function selectSample(id) {
            document.getElementById('patientIdInput').value = id;
        }
    </script>

</body>
</html>
