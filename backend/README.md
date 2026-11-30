# Local Job Connect (KaamSetu) — Backend Service & REST API

The **Backend Service** provides a REST API and database synchronization layer for the Local Job Connect ecosystem. It allows multi-device synchronization, employer web job postings, and applicant tracking.

---

## 🛠️ Tech Stack
- **Runtime:** Node.js (v18+)
- **Framework:** Express.js
- **Database:** SQLite / PostgreSQL Relational Schema (`database/schema.sql`)
- **Protocol:** HTTP/JSON REST API with CORS support

---

## 🚀 How to Run the Backend Server

```bash
cd backend
npm install
npm start
```
By default, the server runs on **`http://localhost:5000`**.

---

## 📡 REST API Reference

### 1. Health & Statistics
- **`GET /api/health`**
  - Returns server status, active job counts, and registered worker stats.

### 2. Jobs
- **`GET /api/jobs`**
  - Query parameters: `?search=...`, `?category=...`, `?location=...`, `?status=ACTIVE`
  - Returns array of active job opportunities.
- **`GET /api/jobs/:id`**
  - Returns full job details, wage, employer contact, and applicant list.
- **`POST /api/jobs`**
  - Request Body:
    ```json
    {
      "title": "Electrician needed for house wiring",
      "trade_category": "Electrician",
      "daily_wage": 700,
      "location": "Guntur (2 km)",
      "employer_name": "Ramesh Babu",
      "employer_phone": "9876543210",
      "description": "Wiring work for a 2BHK flat",
      "is_urgent": 1
    }
    ```

### 3. Workers (Talent Directory)
- **`GET /api/workers`**
  - Query parameters: `?skill=Carpentry`, `?location=Mangalpur`
  - Returns verified local artisan profiles, daily rates, and phone numbers.

### 4. Applications
- **`POST /api/applications`**
  - Request Body:
    ```json
    {
      "job_id": 1,
      "worker_name": "Raju Mason",
      "worker_phone": "9876543210",
      "worker_skill": "Masonry"
    }
    ```
- **`GET /api/applications/worker/:phone`**
  - Retrieves all applications submitted by a specific phone number.

---

## 🗄️ Database Schema
Located at [`database/schema.sql`](database/schema.sql):
- **`jobs`**: Id, title, description, trade_category, daily_wage, location, employer_name, employer_phone, is_urgent, status.
- **`workers`**: Id, name, phone, trade_skill, location, expected_daily_wage, rating, is_verified.
- **`job_applications`**: Id, job_id, worker_name, worker_phone, worker_skill, applied_date, status.
