<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<%@ page import="java.util.List" %>
<%@ page import="java.util.Map" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GeneSafeRx - Prediction History</title>
    <link rel="preconnect" href="https://fonts.googleapis.com">
    <link rel="preconnect" href="https://fonts.gstatic.com" crossorigin>
    <link href="https://fonts.googleapis.com/css2?family=Inter:wght@300;400;500;600;700&display=swap" rel="stylesheet">
    <style>
        :root {
            --bg-primary: #0b1329;
            --bg-secondary: #111c38;
            --card-bg: rgba(23, 37, 72, 0.7);
            --card-border: rgba(255, 255, 255, 0.1);
            --text-primary: #f8fafc;
            --text-secondary: #94a3b8;
            --accent-blue: #38bdf8;
            --accent-green: #10b981;
            --accent-amber: #f59e0b;
            --accent-red: #ef4444;
            --radius-lg: 16px;
            --radius-md: 10px;
            --radius-sm: 6px;
        }

        * {
            box-sizing: border-box;
            margin: 0;
            padding: 0;
        }

        body {
            font-family: 'Inter', system-ui, -apple-system, sans-serif;
            background-color: var(--bg-primary);
            background-image: 
                radial-gradient(at 0% 0%, rgba(56, 189, 248, 0.12) 0px, transparent 50%),
                radial-gradient(at 100% 100%, rgba(16, 185, 129, 0.08) 0px, transparent 50%);
            color: var(--text-primary);
            min-height: 100vh;
            padding: 2rem 1rem;
            line-height: 1.5;
        }

        .container {
            max-width: 1100px;
            margin: 0 auto;
        }

        /* Header */
        .header {
            text-align: center;
            margin-bottom: 2rem;
        }

        .header h1 {
            font-size: 2.2rem;
            font-weight: 700;
            background: linear-gradient(135deg, #38bdf8, #818cf8);
            -webkit-background-clip: text;
            -webkit-text-fill-color: transparent;
            margin-bottom: 0.4rem;
        }

        .header p {
            color: var(--text-secondary);
            font-size: 0.95rem;
        }

        /* Patient Banner */
        .patient-banner {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            backdrop-filter: blur(12px);
            border-radius: var(--radius-lg);
            padding: 1.2rem 1.8rem;
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 1.8rem;
            flex-wrap: wrap;
            gap: 1rem;
        }

        .patient-banner h2 {
            font-size: 1.3rem;
            font-weight: 600;
        }

        .patient-banner span {
            color: var(--accent-blue);
            font-weight: 700;
        }

        /* Error Box */
        .error-card {
            background: rgba(239, 68, 68, 0.12);
            border: 1px solid rgba(239, 68, 68, 0.3);
            border-radius: var(--radius-lg);
            padding: 1.5rem;
            text-align: center;
            margin-bottom: 1.5rem;
            color: var(--accent-red);
        }

        /* Empty State */
        .empty-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            border-radius: var(--radius-lg);
            padding: 3rem 1.5rem;
            text-align: center;
            color: var(--text-secondary);
            font-size: 1.05rem;
            margin-bottom: 2rem;
        }

        /* Table Card */
        .table-card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            backdrop-filter: blur(12px);
            border-radius: var(--radius-lg);
            padding: 1.5rem;
            margin-bottom: 2rem;
            overflow-x: auto;
        }

        table {
            width: 100%;
            border-collapse: collapse;
            font-size: 0.9rem;
            text-align: left;
        }

        th {
            background: rgba(15, 23, 42, 0.6);
            color: var(--text-secondary);
            font-weight: 600;
            padding: 0.8rem 1rem;
            border-bottom: 1px solid rgba(255, 255, 255, 0.1);
            white-space: nowrap;
            text-transform: uppercase;
            font-size: 0.75rem;
            letter-spacing: 0.04em;
        }

        td {
            padding: 0.9rem 1rem;
            border-bottom: 1px solid rgba(255, 255, 255, 0.05);
            color: var(--text-primary);
            vertical-align: middle;
        }

        tr:hover td {
            background: rgba(255, 255, 255, 0.02);
        }

        .risk-tag {
            display: inline-block;
            padding: 0.2rem 0.6rem;
            border-radius: var(--radius-sm);
            font-weight: 700;
            font-size: 0.75rem;
            text-transform: uppercase;
        }

        .risk-HIGH {
            background: rgba(239, 68, 68, 0.2);
            color: #fca5a5;
            border: 1px solid rgba(239, 68, 68, 0.4);
        }

        .risk-MODERATE {
            background: rgba(245, 158, 11, 0.2);
            color: #fcd34d;
            border: 1px solid rgba(245, 158, 11, 0.4);
        }

        .risk-LOW, .risk-SAFE {
            background: rgba(16, 185, 129, 0.2);
            color: #6ee7b7;
            border: 1px solid rgba(16, 185, 129, 0.4);
        }

        .prob-text {
            font-family: monospace;
            font-size: 0.8rem;
            color: var(--accent-blue);
            max-width: 180px;
            word-break: break-all;
        }

        .btn-back {
            display: inline-block;
            background: #334155;
            color: #fff;
            padding: 0.7rem 1.5rem;
            border-radius: var(--radius-md);
            text-decoration: none;
            font-weight: 500;
            transition: all 0.2s;
        }

        .btn-back:hover {
            background: #475569;
        }

        .actions {
            text-align: center;
            margin-top: 2rem;
        }
    </style>
</head>
<body>

<div class="container">

    <!-- Top Navigation Links -->
    <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 1.5rem; padding-bottom: 1rem; border-bottom: 1px solid rgba(255, 255, 255, 0.1);">
        <a href="dashboard.jsp" style="color: var(--accent-blue); font-size: 0.9rem; text-decoration: none; font-weight: 500;">← Back to Dashboard</a>
        <div style="display: flex; gap: 1rem; align-items: center;">
            <a href="index.html" style="color: #94a3b8; font-size: 0.9rem; text-decoration: none;">New Analysis</a>
            <a href="dashboard.jsp" style="color: #94a3b8; font-size: 0.9rem; text-decoration: none;">Dashboard</a>
            <a href="logout" style="color: #ef4444; font-size: 0.9rem; text-decoration: none; font-weight: 500;">Sign Out</a>
        </div>
    </div>

    <!-- Header -->
    <header class="header">
        <h1>GeneSafeRx</h1>
        <p>Genetic-Based Drug Response Risk Prediction System</p>
    </header>

    <%
        String patientId = (String) request.getAttribute("patientId");
        String errorMsg = (String) request.getAttribute("errorMessage");
        List<Map<String, Object>> historyList = (List<Map<String, Object>>) request.getAttribute("historyList");
    %>

    <div class="patient-banner">
        <h2>Prediction History for Patient: <span><%= (patientId != null ? patientId : "N/A") %></span></h2>
    </div>

    <% if (errorMsg != null && !errorMsg.trim().isEmpty()) { %>
        <div class="error-card">
            <p><%= errorMsg %></p>
        </div>
    <% } %>

    <% if (historyList == null || historyList.isEmpty()) { %>
        <div class="empty-card">
            No prediction history found for this patient.
        </div>
    <% } else { %>
        <div class="table-card">
            <table>
                <thead>
                    <tr>
                        <th>ID</th>
                        <th>Timestamp</th>
                        <th>Genotypes</th>
                        <th>Factors (F1/F2/F3)</th>
                        <th>Rule Risk</th>
                        <th>ML Risk</th>
                        <th>ML Probabilities</th>
                        <th>Combined Risk</th>
                        <th>Consensus</th>
                    </tr>
                </thead>
                <tbody>
                    <% for (Map<String, Object> rec : historyList) { 
                        String combinedRisk = String.valueOf(rec.get("combined_risk"));
                    %>
                    <tr>
                        <td>#<%= rec.get("prediction_id") %></td>
                        <td style="white-space: nowrap; color: var(--text-secondary);"><%= rec.get("prediction_timestamp") %></td>
                        <td>
                            <strong>CYP2C9:</strong> <%= rec.get("cyp2c9") %><br>
                            <strong>VKORC1:</strong> <%= rec.get("vkorc1") %>
                        </td>
                        <td>
                            F1: <%= rec.get("f1") %><br>
                            F2: <%= rec.get("f2") %><br>
                            F3: <%= rec.get("f3") %>
                        </td>
                        <td><%= rec.get("rule_risk") %></td>
                        <td><%= rec.get("ml_risk") %></td>
                        <td><div class="prob-text"><%= rec.get("ml_probabilities") %></div></td>
                        <td>
                            <span class="risk-tag risk-<%= combinedRisk %>"><%= combinedRisk %></span>
                        </td>
                        <td style="font-size: 0.85rem;"><%= rec.get("consensus_status") %></td>
                    </tr>
                    <% } %>
                </tbody>
            </table>
        </div>
    <% } %>

    <div class="actions">
        <a href="index.html" class="btn-back">Back to Patient Search</a>
    </div>

</div>

</body>
</html>
