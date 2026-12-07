# Deploying GeneSafeRx on Google Compute Engine (GCP)

This guide walks you through deploying the complete **GeneSafeRx** stack (**Tomcat 9 + Java Web App**, **Python FastAPI ML API**, and **MySQL 8**) on a single **Google Compute Engine (GCE)** Ubuntu virtual machine using Docker Compose.

---

## 1. Create a Compute Engine VM in Google Cloud Console

1. Open the **Google Cloud Console** → **Compute Engine** → **VM instances** → **Create Instance**.
2. Recommended settings:
   - **Name:** `genesafe-rx-vm`
   - **Region / Zone:** Any region close to you (e.g., `asia-south1` or `us-central1`)
   - **Machine type:** `e2-small` (2 vCPU, 2 GB RAM — recommended for running MySQL + Tomcat + Python ML together smoothly)
   - **Boot disk:** **Ubuntu 24.04 LTS** (or 22.04 LTS), 20 GB Balanced/Standard persistent disk
   - **Firewall:** Check **Allow HTTP traffic** (optional if using port 80)
3. Click **Create**.

### Open Port `8080` in GCP Firewall
1. Go to **VPC network** → **Firewall** → **Create firewall rule**.
2. Set:
   - **Name:** `allow-genesafe-8080`
   - **Direction:** Ingress
   - **Targets:** All instances in the network (or add a network tag like `genesafe-web`)
   - **Source IPv4 ranges:** `0.0.0.0/0`
   - **Protocols and ports:** TCP `8080`
3. Click **Create**.

*(If you prefer opening the site on standard port `80` without `:8080`, keep `WEB_PORT=80` in `.env` and enable **Allow HTTP traffic** on the VM.)*

---

## 2. SSH into Your VM & Install Docker

Click **SSH** next to your VM in Google Cloud Console, then run:

```bash
sudo apt-get update
sudo apt-get install -y docker.io docker-compose-v2 git
sudo systemctl enable --now docker
sudo usermod -aG docker $USER
newgrp docker
```

Verify Docker works:
```bash
docker --version
docker compose version
```

---

## 3. Get Your Project Files onto the VM

Clone your GitHub repository (replace `<your-repo-url>` with your actual GitHub repo URL):

```bash
git clone <your-repo-url>
cd GeneSafeRx_Complete_Master
```

*(Or upload the `GeneSafeRx_Complete_Master` folder via the SSH window's **Upload file** option or `gcloud compute scp`.)*

---

## 4. Configure Environment Variables (`.env`)

Create `.env` from `.env.example`:

```bash
cp .env.example .env
nano .env
```

Fill in strong passwords and your Gemini API key:
```dotenv
DB_USER=genesafe_app
DB_PASS=YourStrongAppPassword123!
MYSQL_ROOT_PASSWORD=YourStrongRootPassword123!
GEMINI_API_KEY=your_actual_gemini_api_key
WEB_PORT=8080
```
Save and exit (`Ctrl+O`, `Enter`, `Ctrl+X`).

---

## 5. Build and Start All 3 Services

```bash
docker compose up -d --build
```

Check that `db`, `ml`, and `web` are running and healthy:
```bash
docker compose ps
docker compose logs -f web
```
Press `Ctrl+C` once Tomcat prints `Server startup in [...] milliseconds`.

---

## 6. Load the 4,002 Synthetic Patients into MySQL (One-Time Setup)

MySQL automatically creates the `genesafe_rx` tables (`users`, `patients`, `prediction_history`) from `sql/init_schema.sql` on first startup. Next, import the synthetic patient CSV rows by running `PatientDataMigration` inside the `web` container:

```bash
docker compose exec web java -cp "/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" PatientDataMigration
```

Verify the Python ML API is healthy internally:
```bash
docker compose exec ml python -c "import urllib.request; print(urllib.request.urlopen('http://127.0.0.1:8000/health').read().decode())"
```

---

## 7. Open Your Live Application

Find your VM's **External IP** in the Compute Engine console, then open:

- **Landing Page:** `http://<EXTERNAL_IP>:8080/`
- **Doctor Registration:** `http://<EXTERNAL_IP>:8080/register.jsp`
- **Doctor Login:** `http://<EXTERNAL_IP>:8080/login.jsp`

*(Optional: to create a doctor or admin account via CLI inside the container:)*
```bash
docker compose exec web java -cp "/usr/local/tomcat/webapps/ROOT/WEB-INF/classes:/usr/local/tomcat/webapps/ROOT/WEB-INF/lib/*" CreateDoctorAccount dr_smith dr.smith@hospital.org "Dr. Jane Smith" DoctorPass@123
```

---

## Useful Maintenance Commands

- **View logs:** `docker compose logs -f`
- **Restart after updating `.env` or code:** `docker compose up -d --build`
- **Stop everything (keeps MySQL data):** `docker compose down`
