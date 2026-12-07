# GeneSafeRx — Pharmacogenomic Drug Response Risk Prediction System

**GeneSafeRx** is an academic pharmacogenomics decision-support web application built to help practitioners explore how a patient's genetic profile (**CYP2C9** and **VKORC1**) relates to **Warfarin** response risk.

Instead of relying on a single calculation, GeneSafeRx brings together three layers in one clean clinical portal:
1. **A Deterministic Rule Engine (Java)** — evaluates known genotype rules and risk weights (`f1`, `f2`, `f3`) into clear risk tiers (`SAFE`, `MODERATE`, `HIGH`).
2. **A Machine Learning Microservice (Python / FastAPI)** — runs a trained `RandomForestClassifier` on patient genetics and demographics (`LOW`, `MODERATE`, `HIGH`) with class probabilities, and gracefully falls back to the rule engine if the ML server is offline.
3. **An Educational AI Assistant (Gemini API)** — translates prediction results into beginner-friendly, point-wise explanations and answers general pharmacogenomics questions while blocking unsafe dosing/prescribing queries.

> **Disclaimer:** GeneSafeRx is an **academic and educational prototype** using synthetic patient data (`4,002` records). It is **not** a medical device and must **not** be used for real-world clinical decisions, prescribing, or Warfarin dosing.

---

## Key Features

- **Doctor Portal & Authentication**
  - Session-based login and logout (`LoginServlet`, `LogoutServlet`) backed by MySQL and **BCrypt** password hashing (work factor `12`).
  - Route protection via `AuthenticationFilter` so clinical pages (`dashboard.jsp`, `index.jsp`, `result.jsp`, `history.jsp`, `/predict`, `/PredictionHistoryServlet`, `/chatbot`) require an authenticated session.
  - Doctor registration (`register.jsp` / `RegisterDoctorServlet`) and CLI provisioning utilities (`CreateDoctorAccount`, `CreateAdminAccount`), plus admin review views (`admin/pending.jsp`).

- **Hybrid Warfarin Risk Prediction (`RiskServlet`)**
  - Looks up patient demographics and genotypes (`CYP2C9`, `VKORC1`) by Patient ID.
  - Computes rule-based features (`f1`, `f2`, `f3`) using `data/genotype_rules.csv` and `data/risk_weights.csv`.
  - Queries the local FastAPI ML service (`http://127.0.0.1:8000/predict`) for ML risk prediction and probabilities.
  - Combines Rule + ML tiers with a safety-first consensus check (**Concordant** vs. **Discordant**, prioritizing the higher risk tier) and stores each run in MySQL `prediction_history`.

- **Point-Wise AI Explanations & Assistant (`ChatbotProxyServlet`)**
  - **"Explain My Prediction with AI"** on `result.jsp` breaks down the gene interpretation, scores, and model comparison into clean, easy-to-read headings and bullet points.
  - **Floating AI Assistant** (`js/chatbot.js`) answers educational pharmacogenomics questions in a structured point-wise format.
  - Built-in safety guard refuses medication dosing or individualized treatment requests, and automatic model fallback switches across Gemini Flash models if a model hits high demand or timeouts.

---

## Tech Stack & Dependencies

### Backend & Web (Java)
- **JDK / Runtime:** Java (compiled with JDK 24), Apache Tomcat 9 (Servlet API 3.0, JSP)
- **Libraries (`lib/`):**
  - `gson-2.10.1.jar` — JSON parsing and serialization
  - `jbcrypt-0.4.jar` — BCrypt password hashing & verification
  - `mysql-connector-j-8.3.0.jar` — MySQL 8 JDBC driver
  - `servlet-api.jar` — Compile-time Servlet API *(excluded from the deployable WAR)*

### Machine Learning API (Python)
- **Python 3.13+** with dependencies listed in `ml/requirements.txt`:
  - `fastapi`, `uvicorn`, `pandas`, `numpy`, `scikit-learn`, `joblib`, `pydantic`

### Database & External API
- **MySQL 8.0** (`genesafe_rx` database: `users`, `patients`, `prediction_history`)
- **Google Gemini API** (configured server-side via `GEMINI_API_KEY`)

---

## Project Structure

```text
GeneSafeRx_Complete_Master/
├── src/                      # Production Java servlets, filters, risk engine, ML client & DB utilities
├── webcontent/               # JSPs, HTML pages, CSS, JS, images, and runtime CSV datasets
│   ├── admin/                # Admin pending doctor approval view (pending.jsp)
│   ├── css/                  # design-system.css & chatbot.css
│   ├── js/                   # Floating AI assistant widget (chatbot.js)
│   ├── img/                  # UI icons
│   └── data/                 # Runtime copies of CSV rules, weights, and patients
├── WEB-INF/
│   └── web.xml               # Servlet & filter mappings and session timeout configuration
├── bin/WEB-INF/classes/      # Compiled production Java .class files (Java 21 LTS)
├── lib/                      # Java JAR dependencies
├── ml/                       # FastAPI ML server (api.py), pinned requirements.txt & random_forest.pkl
├── data/                     # Master CSV datasets and feature documentation (FEATURES.md)
├── sql/                      # MySQL schema scripts (init_schema.sql & doctor_auth_migration.sql)
├── testing/                  # Java and Python test suites (excluded from production WAR)
├── build.bat                 # Compiles production src/*.java for Java 21 LTS
├── build-tests.bat           # Compiles testing/*.java into bin_tests/
├── package-war.bat           # Builds deploy/GeneSafeRx.war in a separate deploy/ folder
├── start-ml-api.bat          # Starts the FastAPI ML server on 127.0.0.1:8000
├── Dockerfile                # Tomcat 9 + JDK 21 container for the Java web app
├── ml/Dockerfile             # Python 3.13 container for the FastAPI ML service
├── docker-compose.yml        # Multi-container setup (Tomcat + FastAPI ML + MySQL 8)
├── DEPLOY_GCP.md             # Step-by-step Google Compute Engine deployment guide
└── deploy/GeneSafeRx.war     # Pre-built production Web Application Archive (Java 21 LTS)
```

---

## Getting Started (Local Setup)

### 1. Set Up the MySQL Database
1. Start **MySQL 8.0** and create the `genesafe_rx` database:
   ```sql
   CREATE DATABASE IF NOT EXISTS genesafe_rx;
   ```
2. Initialize all required tables (`users`, `patients`, `prediction_history`):
   ```bash
   mysql -u root -p genesafe_rx < sql/init_schema.sql
   ```
3. Set your database credentials as environment variables (or JVM `-Ddb.user` / `-Ddb.pass` options in Tomcat):
   - `DB_HOST` (default: `localhost`)
   - `DB_PORT` (default: `3306`)
   - `DB_NAME` (default: `genesafe_rx`)
   - `DB_USER` *(required)*
   - `DB_PASS` *(required)*

4. Import the synthetic patient dataset into MySQL (optional if already imported):
   ```powershell
   java -cp "bin\WEB-INF\classes;lib\*" PatientDataMigration
   ```

### 2. Configure the Gemini AI API Key (Optional, for AI Features)
Set your Gemini API key in your environment before starting Tomcat:
```powershell
setx GEMINI_API_KEY "YOUR_GEMINI_API_KEY" /M
```
*(Use `/M` for System scope if Tomcat runs as a Windows service under `LocalService`, then restart Tomcat.)*

### 3. Start the Python ML API Server
Install Python packages once:
```powershell
pip install -r ml\requirements.txt
```
Then launch the ML API on port `8000` by running:
```powershell
.\start-ml-api.bat
```
Verify it is live at `http://127.0.0.1:8000/health`. *(If you skip this step, the Java app still works using Rule Engine fallback.)*

### 4. Build & Deploy to Apache Tomcat 9
- To recompile and package a deployment WAR into the separate `deploy/` folder:
  ```powershell
  .\package-war.bat
  ```
- Copy `deploy\GeneSafeRx.war` into your Tomcat `webapps/` folder and start Tomcat.
- Open the portal in your browser:
  - **Landing Page:** `http://localhost:8080/GeneSafeRx/`
  - **Doctor Login:** `http://localhost:8080/GeneSafeRx/login.jsp`
  - **Doctor Registration:** `http://localhost:8080/GeneSafeRx/register.jsp`

### 5. Provision Accounts via CLI (Optional)
- **Create a Doctor account:**
  ```powershell
  java -cp "bin\WEB-INF\classes;lib\*" CreateDoctorAccount dr_smith dr.smith@hospital.org "Dr. Jane Smith" YourPassword123
  ```
- **Create an Admin account (requires an interactive terminal for hidden password input):**
  ```powershell
  java -cp "bin\WEB-INF\classes;lib\*" CreateAdminAccount
  ```

---

## Running Tests

From the project root:
```powershell
.\build-tests.bat
java -cp "bin_tests;bin\WEB-INF\classes;lib\*" AuthAndRegressionTestSuite
java -ea -cp "bin_tests;bin\WEB-INF\classes;lib\*" ChatbotProxyServletTest
java -cp "bin_tests;bin\WEB-INF\classes;lib\*" VerificationTest
```

---

## Cloud Deployment (Google Compute Engine)

Ready to deploy online? Follow **[DEPLOY_GCP.md](DEPLOY_GCP.md)** for a complete step-by-step guide to running all three services (Tomcat 9, Python FastAPI ML, and MySQL 8) on a Google Compute Engine VM with Docker Compose.

---

## Notes Before Pushing to GitHub

- **Never commit secrets:** Keep `GEMINI_API_KEY`, `DB_USER`, and `DB_PASS` in environment variables—never hardcode them in source files.
- **Avoid uploading build artifacts if you want a lighter repository:** You may optionally exclude `bin/`, `GeneSafeRx.war`, and `ml/__pycache__/` via `.gitignore`, since anyone cloning the repo can regenerate `bin/` and `GeneSafeRx.war` using `package-war.bat`.
