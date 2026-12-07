<%@ page contentType="text/html;charset=UTF-8" language="java" %>
<!DOCTYPE html>
<html lang="en">
<head>
    <meta charset="UTF-8">
    <meta name="viewport" content="width=device-width, initial-scale=1.0">
    <title>GeneSafeRx - Risk Prediction Report</title>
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
            --text-muted: #64748b;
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
            max-width: 900px;
            margin: 0 auto;
        }

        /* Top Header */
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

        /* Error Alert Box */
        .error-card {
            background: rgba(239, 68, 68, 0.12);
            border: 1px solid rgba(239, 68, 68, 0.3);
            border-radius: var(--radius-lg);
            padding: 2rem;
            text-align: center;
            margin-bottom: 2rem;
        }

        .error-card h2 {
            color: var(--accent-red);
            font-size: 1.4rem;
            margin-bottom: 0.8rem;
        }

        .error-card p {
            color: var(--text-primary);
            font-size: 1rem;
            margin-bottom: 1.5rem;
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

        /* Hero Banner */
        .hero-banner {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            backdrop-filter: blur(12px);
            border-radius: var(--radius-lg);
            padding: 1.8rem;
            display: flex;
            align-items: center;
            justify-content: space-between;
            margin-bottom: 1.8rem;
            flex-wrap: wrap;
            gap: 1rem;
        }

        .hero-title h3 {
            font-size: 0.85rem;
            text-transform: uppercase;
            letter-spacing: 0.05em;
            color: var(--text-secondary);
            margin-bottom: 0.3rem;
        }

        .hero-title h2 {
            font-size: 1.6rem;
            font-weight: 600;
        }

        .risk-badge {
            display: inline-flex;
            align-items: center;
            justify-content: center;
            padding: 0.5rem 1.4rem;
            border-radius: 30px;
            font-weight: 700;
            font-size: 1.1rem;
            letter-spacing: 0.03em;
            text-transform: uppercase;
        }

        .risk-HIGH {
            background: rgba(239, 68, 68, 0.2);
            color: #fca5a5;
            border: 1px solid rgba(239, 68, 68, 0.5);
        }

        .risk-MODERATE {
            background: rgba(245, 158, 11, 0.2);
            color: #fcd34d;
            border: 1px solid rgba(245, 158, 11, 0.5);
        }

        .risk-LOW, .risk-SAFE {
            background: rgba(16, 185, 129, 0.2);
            color: #6ee7b7;
            border: 1px solid rgba(16, 185, 129, 0.5);
        }

        /* Section Cards */
        .card {
            background: var(--card-bg);
            border: 1px solid var(--card-border);
            backdrop-filter: blur(12px);
            border-radius: var(--radius-lg);
            padding: 1.5rem;
            margin-bottom: 1.5rem;
        }

        .card-header {
            display: flex;
            align-items: center;
            gap: 0.6rem;
            margin-bottom: 1.2rem;
            border-bottom: 1px solid rgba(255, 255, 255, 0.06);
            padding-bottom: 0.8rem;
        }

        .card-header h2 {
            font-size: 1.15rem;
            font-weight: 600;
            color: var(--text-primary);
        }

        .card-header .step-tag {
            background: rgba(56, 189, 248, 0.15);
            color: var(--accent-blue);
            font-size: 0.75rem;
            font-weight: 600;
            padding: 0.2rem 0.6rem;
            border-radius: var(--radius-sm);
        }

        /* Info Grid */
        .info-grid {
            display: grid;
            grid-template-columns: repeat(auto-fit, minmax(200px, 1fr));
            gap: 1.2rem;
        }

        .info-item {
            background: rgba(15, 23, 42, 0.5);
            padding: 0.9rem 1.1rem;
            border-radius: var(--radius-md);
            border: 1px solid rgba(255, 255, 255, 0.04);
        }

        .info-label {
            font-size: 0.8rem;
            color: var(--text-secondary);
            margin-bottom: 0.25rem;
            text-transform: uppercase;
            letter-spacing: 0.03em;
        }

        .info-value {
            font-size: 1.05rem;
            font-weight: 600;
            color: var(--text-primary);
        }

        .prob-box {
            background: rgba(15, 23, 42, 0.6);
            padding: 1rem;
            border-radius: var(--radius-md);
            border: 1px solid rgba(56, 189, 248, 0.2);
            font-family: monospace;
            font-size: 0.95rem;
            color: var(--accent-blue);
            word-break: break-all;
        }

        /* Disclaimer Alert */
        .disclaimer-card {
            background: rgba(245, 158, 11, 0.1);
            border: 1px solid rgba(245, 158, 11, 0.3);
            border-radius: var(--radius-lg);
            padding: 1.3rem 1.5rem;
            margin-top: 2rem;
            display: flex;
            gap: 1rem;
            align-items: flex-start;
        }

        .disclaimer-icon {
            font-size: 1.5rem;
            line-height: 1;
        }

        .disclaimer-text h4 {
            color: var(--accent-amber);
            font-size: 0.95rem;
            margin-bottom: 0.3rem;
            font-weight: 600;
        }

        .disclaimer-text p {
            color: var(--text-secondary);
            font-size: 0.85rem;
            line-height: 1.4;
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

    <%-- ERROR CHECK & BANNER --%>
    <%
        String errorMsg = (String) request.getAttribute("errorMessage");
        if (errorMsg != null && !errorMsg.trim().isEmpty()) {
    %>
        <div class="error-card">
            <h2>Patient Prediction Error</h2>
            <p><%= errorMsg %></p>
            <a href="index.html" class="btn-back">← Search Another Patient</a>
        </div>
    <%
        } else {
    %>

    <!-- HERO SUMMARY BANNER -->
    <div class="hero-banner">
        <div class="hero-title">
            <h3>Combined Risk Classification</h3>
            <h2>${combinedRisk}</h2>
        </div>
        <div>
            <span class="risk-badge risk-${combinedRisk}">${combinedRisk} RISK</span>
        </div>
    </div>

    <!-- 1. PATIENT INFORMATION -->
    <div class="card">
        <div class="card-header">
            <span class="step-tag">Section 1</span>
            <h2>Patient Information</h2>
        </div>
        <div class="info-grid">
            <div class="info-item">
                <div class="info-label">Patient ID</div>
                <div class="info-value">${patientId}</div>
            </div>
            <div class="info-item">
                <div class="info-label">Patient Name</div>
                <div class="info-value">${patientName}</div>
            </div>
            <div class="info-item">
                <div class="info-label">Age</div>
                <div class="info-value">${age} years</div>
            </div>
            <div class="info-item">
                <div class="info-label">Gender</div>
                <div class="info-value">${gender}</div>
            </div>
            <div class="info-item">
                <div class="info-label">Weight</div>
                <div class="info-value">${weight} kg</div>
            </div>
            <div class="info-item">
                <div class="info-label">Target Medication</div>
                <div class="info-value" style="color: var(--accent-blue);">${drug}</div>
            </div>
        </div>
    </div>

    <!-- 2. GENETIC INFORMATION -->
    <div class="card">
        <div class="card-header">
            <span class="step-tag">Section 2</span>
            <h2>Genetic Information</h2>
        </div>
        <div class="info-grid">
            <div class="info-item">
                <div class="info-label">CYP2C9 Genotype</div>
                <div class="info-value">${cyp2c9}</div>
                <div style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.2rem;">Interpretation: ${metabolism}</div>
            </div>
            <div class="info-item">
                <div class="info-label">VKORC1 Genotype</div>
                <div class="info-value">${vkorc1}</div>
                <div style="font-size: 0.85rem; color: var(--text-secondary); margin-top: 0.2rem;">Interpretation: ${sensitivity}</div>
            </div>
        </div>
    </div>

    <!-- 3. RULE ENGINE ANALYSIS -->
    <div class="card">
        <div class="card-header">
            <span class="step-tag">Section 3</span>
            <h2>Rule Engine Analysis</h2>
        </div>
        <div class="info-grid">
            <div class="info-item">
                <div class="info-label">Non-Normal Factors (F1)</div>
                <div class="info-value">${f1}</div>
            </div>
            <div class="info-item">
                <div class="info-label">Risk Points Score (F2)</div>
                <div class="info-value">${riskScore}</div>
            </div>
            <div class="info-item">
                <div class="info-label">High-Risk Flag (F3)</div>
                <div class="info-value">${f3}</div>
            </div>
            <div class="info-item">
                <div class="info-label">Rule Engine Risk Level</div>
                <div class="info-value">${ruleRisk}</div>
            </div>
        </div>
    </div>

    <!-- 4. MACHINE LEARNING ANALYSIS -->
    <div class="card">
        <div class="card-header">
            <span class="step-tag">Section 4</span>
            <h2>Machine Learning Analysis (Random Forest)</h2>
        </div>
        <div class="info-grid" style="margin-bottom: 1rem;">
            <div class="info-item">
                <div class="info-label">ML Model Risk Prediction</div>
                <div class="info-value">${mlRisk}</div>
            </div>
        </div>
        <div class="info-label" style="margin-bottom: 0.4rem;">Model Class Probabilities (predict_proba)</div>
        <div class="prob-box">
            ${mlProbabilities}
        </div>
    </div>

    <!-- 5. FINAL COMBINED RISK -->
    <div class="card" style="border-color: rgba(56, 189, 248, 0.4);">
        <div class="card-header">
            <span class="step-tag">Section 5</span>
            <h2>Final Combined Risk & Consensus</h2>
        </div>
        <div class="info-grid">
            <div class="info-item">
                <div class="info-label">Final Risk Tier</div>
                <div class="info-value" style="color: var(--accent-blue);">${combinedRisk}</div>
            </div>
            <div class="info-item" style="grid-column: span 2;">
                <div class="info-label">Consensus Status</div>
                <div class="info-value">${consensusStatus}</div>
            </div>
        </div>
    </div>

    <!-- 6. EXPLANATION -->
    <div class="card">
        <div class="card-header">
            <span class="step-tag">Section 6</span>
            <h2>Risk Score Explanation</h2>
        </div>
        <p style="font-size: 0.9rem; color: var(--text-secondary); line-height: 1.6;">
            The Rule Engine evaluated <strong>${cyp2c9}</strong> (${metabolism}) and <strong>${vkorc1}</strong> (${sensitivity}), producing a weighted risk score of <strong>${riskScore}</strong> (F2) and high-risk condition status <strong>${f3}</strong> (F3). The Random Forest Machine Learning model evaluated the 6 engineered features and outputted a prediction of <strong>${mlRisk}</strong> with probabilities <code>${mlProbabilities}</code>. The combined risk assessment evaluated consensus and selected <strong>${combinedRisk}</strong> (${consensusStatus}).
        </p>
    </div>
        <!-- 7. AI EXPLANATION ACTION -->
        <div class="card" id="ai-explanation-card" style="display:none;">
            <div class="card-header">
                <span class="step-tag">AI Explanation</span>
                <h2>AI Generated Explanation</h2>
            </div>
            <div id="ai-explanation-content" class="info-grid" style="grid-template-columns: 1fr;">
                <p class="info-value" style="color: var(--text-primary);">Loading...</p>
            </div>
        </div>
    <!-- 7. PROTOTYPE DISCLAIMER -->
    <div class="disclaimer-card">
        <div class="disclaimer-icon">⚠️</div>
        <div class="disclaimer-text">
            <h4>Educational Prototype Disclaimer</h4>
            <p>This system is a decision-support prototype and does not provide autonomous clinical dosing or prescribing recommendations.</p>
        </div>
    </div>

    <!-- Action Link -->
    <div class="actions">
        <a href="index.html" class="btn-back">← Analyze Another Patient</a>
        <a href="PredictionHistoryServlet?patientId=${patientId}" class="btn-back" style="background: var(--accent-blue); color: #0b1329; margin-left: 1rem; font-weight: 600;">View Patient History</a>
        <button id="explain-btn" class="btn-back" style="background: var(--accent-green); color: #0b1329; margin-left: 1rem; font-weight: 600;">Explain My Prediction with AI</button>
    </div>
    <script>
        function appendInlineFormatted(parent, text) {
            const parts = text.split(/(\*\*[^*]+\*\*)/g);
            for (const part of parts) {
                if (part.startsWith('**') && part.endsWith('**') && part.length > 4) {
                    const strong = document.createElement('strong');
                    strong.style.color = 'var(--text-primary)';
                    strong.textContent = part.slice(2, -2);
                    parent.appendChild(strong);
                } else if (part) {
                    parent.appendChild(document.createTextNode(part));
                }
            }
        }

        function renderFormattedExplanation(container, text) {
            container.innerHTML = '';
            const lines = String(text || '').replace(/\r\n/g, '\n').split('\n');
            let listEl = null;
            let listType = null;

            const flushList = () => {
                if (listEl) {
                    container.appendChild(listEl);
                    listEl = null;
                    listType = null;
                }
            };

            for (const rawLine of lines) {
                const line = rawLine.trim();
                if (!line) {
                    flushList();
                    continue;
                }

                const headingMatch = line.match(/^[#]{1,4}\s+(.+)$/);
                const boldHeadingMatch = line.match(/^\*\*([^*]+)\*\*:?$/);
                if (headingMatch || boldHeadingMatch) {
                    flushList();
                    const h = document.createElement('h4');
                    h.style.color = 'var(--accent-blue)';
                    h.style.margin = '0.9rem 0 0.35rem';
                    h.style.fontSize = '1rem';
                    h.style.fontWeight = '700';
                    h.textContent = (headingMatch ? headingMatch[1] : boldHeadingMatch[1]).replace(/\*\*/g, '').trim();
                    container.appendChild(h);
                    continue;
                }

                const bulletMatch = line.match(/^(?:[-*•])\s+(.+)$/);
                if (bulletMatch) {
                    if (listType !== 'ul') {
                        flushList();
                        listEl = document.createElement('ul');
                        listEl.style.margin = '0.25rem 0 0.65rem 1.25rem';
                        listEl.style.padding = '0';
                        listEl.style.color = 'var(--text-primary)';
                        listType = 'ul';
                    }
                    const li = document.createElement('li');
                    li.style.marginBottom = '0.4rem';
                    li.style.lineHeight = '1.55';
                    appendInlineFormatted(li, bulletMatch[1]);
                    listEl.appendChild(li);
                    continue;
                }

                const numMatch = line.match(/^\d+[.)]\s+(.+)$/);
                if (numMatch) {
                    if (listType !== 'ol') {
                        flushList();
                        listEl = document.createElement('ol');
                        listEl.style.margin = '0.25rem 0 0.65rem 1.25rem';
                        listEl.style.padding = '0';
                        listEl.style.color = 'var(--text-primary)';
                        listType = 'ol';
                    }
                    const li = document.createElement('li');
                    li.style.marginBottom = '0.4rem';
                    li.style.lineHeight = '1.55';
                    appendInlineFormatted(li, numMatch[1]);
                    listEl.appendChild(li);
                    continue;
                }

                flushList();
                const p = document.createElement('p');
                p.className = 'info-value';
                p.style.color = 'var(--text-primary)';
                p.style.margin = '0 0 0.5rem';
                p.style.lineHeight = '1.55';
                appendInlineFormatted(p, line);
                container.appendChild(p);
            }
            flushList();
        }

        // Disable button to avoid duplicate requests
        const explainBtn = document.getElementById('explain-btn');
        explainBtn.addEventListener('click', function() {
            // Immediately disable the button
            explainBtn.disabled = true;
            const payload = {
                action: 'explainPrediction',
                cyp2c9Interpretation: '${metabolism}',
                vkorc1Interpretation: '${sensitivity}',
                f1: ${f1},
                f2: ${riskScore},
                f3: ${f3},
                ruleRisk: '${ruleRisk}',
                mlRisk: '${mlRisk}',
                hybridRisk: '${combinedRisk}',
                consensusStatus: '${consensusStatus}'
            };
            const card = document.getElementById('ai-explanation-card');
            const contentDiv = document.getElementById('ai-explanation-content');
            card.style.display = 'block';
            // Safe loading indicator using DOM API
            contentDiv.innerHTML = '';
            const loadingP = document.createElement('p');
            loadingP.className = 'info-value';
            loadingP.style.color = 'var(--text-primary)';
            loadingP.textContent = 'Loading...';
            contentDiv.appendChild(loadingP);
            fetch('${pageContext.request.contextPath}/chatbot', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify(payload)
            })
            .then(async res => {
                const raw = await res.text();
                let data;
                try {
                    data = JSON.parse(raw);
                } catch (e) {
                    throw new Error('Unexpected response (HTTP ' + res.status + ').');
                }
                if (!res.ok) {
                    const apiErr = (typeof data.error === 'string' ? data.error : data.error && data.error.message) || ('HTTP ' + res.status);
                    throw new Error(apiErr);
                }
                return data;
            })
            .then(data => {
                const explanation = data.choices && data.choices[0] && data.choices[0].message && data.choices[0].message.content ? data.choices[0].message.content : 'No explanation received.';
                renderFormattedExplanation(contentDiv, explanation);
            })
            .catch(err => {
                // Render error safely
                contentDiv.innerHTML = '';
                const errP = document.createElement('p');
                errP.className = 'info-value';
                errP.style.color = 'var(--accent-red)';
                errP.textContent = 'Error: ' + err.message;
                contentDiv.appendChild(errP);
            })
            .finally(() => {
                // Re‑enable button after request finishes
                explainBtn.disabled = false;
            });
        });
    </script>

    <%
        }
    %>

</div>

</body>
</html>