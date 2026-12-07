<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%
    // Ensure doctor is authenticated; fallback check in case of direct access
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
    <title>Doctor Dashboard — GeneSafeRx</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700;800&family=JetBrains+Mono:wght@400;500&display=swap" rel="stylesheet">
    <link rel="stylesheet" href="css/design-system.css">
    <style>
        .portal-bar {
            background: var(--color-white);
            border-bottom: 1px solid var(--color-border);
            padding: 1rem 2rem;
            display: flex;
            align-items: center;
            justify-content: space-between;
            position: sticky;
            top: 0;
            z-index: 100;
        }
        .user-profile {
            display: flex;
            align-items: center;
            gap: 1rem;
        }
        .user-avatar {
            width: 40px;
            height: 40px;
            background: linear-gradient(135deg, var(--color-teal), var(--color-navy));
            border-radius: 50%;
            display: flex;
            align-items: center;
            justify-content: center;
            color: var(--color-white);
            font-weight: 700;
            font-size: 1rem;
        }
        .user-details {
            display: flex;
            flex-direction: column;
            text-align: right;
        }
        .user-name {
            font-weight: 700;
            color: var(--color-navy);
            font-size: 0.95rem;
        }
        .dashboard-hero {
            background: linear-gradient(135deg, var(--color-dark-navy) 0%, var(--color-navy) 100%);
            color: var(--color-white);
            border-radius: var(--radius-lg);
            padding: 2.5rem;
            margin-bottom: 2.5rem;
            box-shadow: var(--shadow-lg);
            display: flex;
            align-items: center;
            justify-content: space-between;
            flex-wrap: wrap;
            gap: 1.5rem;
        }
        .dashboard-hero h1 {
            font-size: 2rem;
            font-weight: 800;
            margin-bottom: 0.5rem;
            letter-spacing: -0.02em;
        }
        .dashboard-hero p {
            color: #A0B2C6;
            font-size: 1.05rem;
            max-width: 600px;
        }
        .portal-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(340px, 1fr));
            gap: 2rem;
            margin-bottom: 2.5rem;
        }
        .portal-card {
            background: var(--color-white);
            border: 1px solid var(--color-border);
            border-radius: var(--radius-lg);
            padding: 2rem;
            box-shadow: var(--shadow-card);
            display: flex;
            flex-direction: column;
            justify-content: space-between;
            transition: transform 0.2s, box-shadow 0.2s;
        }
        .portal-card:hover {
            transform: translateY(-4px);
            box-shadow: var(--shadow-lg);
            border-color: var(--color-teal);
        }
        .portal-card-icon {
            width: 48px;
            height: 48px;
            border-radius: var(--radius-md);
            background: var(--color-mint);
            color: var(--color-dark-teal);
            display: flex;
            align-items: center;
            justify-content: center;
            font-size: 1.5rem;
            margin-bottom: 1.25rem;
        }
        .portal-card-title {
            font-size: 1.25rem;
            font-weight: 700;
            color: var(--color-navy);
            margin-bottom: 0.6rem;
        }
        .portal-card-desc {
            font-size: 0.92rem;
            color: var(--color-text-secondary);
            line-height: 1.55;
            margin-bottom: 1.5rem;
            flex: 1;
        }
        .status-pill-row {
            display: flex;
            gap: 0.75rem;
            flex-wrap: wrap;
            margin-bottom: 2rem;
        }
        .status-pill {
            background: var(--color-white);
            border: 1px solid var(--color-border);
            padding: 0.6rem 1.2rem;
            border-radius: var(--radius-md);
            font-size: 0.88rem;
            display: flex;
            align-items: center;
            gap: 0.6rem;
        }
        .status-pill-dot {
            width: 9px;
            height: 9px;
            border-radius: 50%;
            background: var(--color-teal);
        }
    </style>
</head>
<body>

    <!-- Top Navigation Bar -->
    <header class="portal-bar">
        <a href="dashboard.jsp" class="brand">
            <div class="brand-icon">🧬</div>
            <div>
                <span class="brand-title">GeneSafeRx</span>
                <span class="brand-subtitle">Clinical Practitioner Portal</span>
            </div>
        </a>

        <div class="user-profile">
            <div class="user-details">
                <span class="user-name"><%= fullName %></span>
                <span style="font-size: 0.75rem; color: var(--color-teal); font-weight: 600; text-transform: uppercase;">
                    <span class="badge badge-mint" style="padding: 0.15rem 0.5rem; font-size: 0.7rem;"><%= role %></span>
                </span>
            </div>
            <div class="user-avatar">
                <%= fullName.substring(0, Math.min(2, fullName.length())).toUpperCase() %>
            </div>
            <a href="logout" class="btn btn-outline-navy btn-sm" title="Safely sign out">
                Sign Out
            </a>
        </div>
    </header>

    <div class="container">

        <!-- Welcome Banner -->
        <div class="dashboard-hero">
            <div>
                <div style="margin-bottom: 0.75rem;">
                    <span class="badge badge-mint">Session Authenticated</span>
                </div>
                <h1>Welcome, <%= fullName %></h1>
                <p>
                    GeneSafeRx Pharmacogenomics Research Suite: Analyze patient genotypes, predict Warfarin sensitivity risk, and audit historical decision logs.
                </p>
            </div>
            <div>
                <a href="index.html" class="btn btn-teal btn-lg">
                    <span>⚡</span> New Patient Analysis
                </a>
            </div>
        </div>

        <!-- System Architecture Status -->
        <div class="status-pill-row">
            <div class="status-pill">
                <div class="status-pill-dot"></div>
                <span>Target Drug: <strong>Warfarin (Coumadin)</strong></span>
            </div>
            <div class="status-pill">
                <div class="status-pill-dot"></div>
                <span>Target Biomarkers: <strong>CYP2C9 (*1/*2/*3) & VKORC1 (-1639G>A)</strong></span>
            </div>
            <div class="status-pill">
                <div class="status-pill-dot"></div>
                <span>Decision Logic: <strong>Dual-Engine (CPIC Rules + RF ML)</strong></span>
            </div>
            <div class="status-pill">
                <div class="status-pill-dot"></div>
                <span>Persistence: <strong>MySQL 8 (prediction_history)</strong></span>
            </div>
        </div>

        <!-- Main Portal Action Cards -->
        <div class="portal-grid">

            <!-- Card 1: Predict -->
            <div class="portal-card">
                <div>
                    <div class="portal-card-icon">🔬</div>
                    <h2 class="portal-card-title">Patient Risk Prediction</h2>
                    <p class="portal-card-desc">
                        Look up an enrolled patient by ID to extract CYP2C9 and VKORC1 genotypes.
                        Executes rule-engine scoring, calls the 6-feature Random Forest ML service,
                        and derives the combined risk consensus.
                    </p>
                </div>
                <a href="index.html" class="btn btn-teal">
                    Launch Prediction Form →
                </a>
            </div>

            <!-- Card 2: History -->
            <div class="portal-card">
                <div>
                    <div class="portal-card-icon">📋</div>
                    <h2 class="portal-card-title">Prediction Audit History</h2>
                    <p class="portal-card-desc">
                        Review previously calculated prediction records for any patient.
                        Inspect the historical audit trail of F1/F2/F3 scores, rule risks,
                        empirical ML probability distributions, and consensus states.
                    </p>
                </div>
                <a href="history.jsp" class="btn btn-outline-teal">
                    View Patient History →
                </a>
            </div>

            <!-- Card 3: Reference Guidelines -->
            <div class="portal-card">
                <div>
                    <div class="portal-card-icon">📚</div>
                    <h2 class="portal-card-title">Biomarker Clinical Reference</h2>
                    <p class="portal-card-desc">
                        Consult CPIC guidelines for CYP2C9 (*1/*1 Normal, *1/*2 & *1/*3 Intermediate, *2/*3 & *3/*3 Poor)
                        and VKORC1 (-1639G>A: G/G Normal, A/G Moderate, A/A High sensitivity).
                    </p>
                </div>
                <div style="display: flex; gap: 0.5rem;">
                    <span class="badge badge-mint">CYP2C9 Clearance</span>
                    <span class="badge badge-navy">VKORC1 Sensitivity</span>
                </div>
            </div>

        </div>

        <!-- Educational Prototype Disclaimer -->
        <div class="disclaimer-card">
            <div class="disclaimer-icon">⚠️</div>
            <div class="disclaimer-content">
                <h4>Academic Research Prototype Disclaimer</h4>
                <p>
                    GeneSafeRx is designed for academic evaluation of pharmacogenomic decision support architectures.
                    It does not provide autonomous clinical dosing or prescribing advice.
                    All medical treatment must be directed by authorized clinical practitioners following institutional guidelines.
                </p>
            </div>
        </div>

    </div>

    <!-- Footer -->
    <footer style="margin-top: 4rem; text-align: center; padding: 2rem; font-size: 0.85rem; color: var(--color-text-secondary); border-top: 1px solid var(--color-border); background: var(--color-white);">
        GeneSafeRx Pharmacogenomics Research System • Tomcat 9 / Servlet API 3.0 • MySQL 8
    </footer>

</body>
</html>
