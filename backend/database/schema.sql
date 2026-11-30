-- ============================================================================
-- Local Job Connect (KaamSetu) Database Schema
-- Compatible with SQLite, PostgreSQL, and Android Room Database
-- ============================================================================

-- Table: jobs
CREATE TABLE IF NOT EXISTS jobs (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    title TEXT NOT NULL,
    description TEXT,
    trade_category TEXT NOT NULL,
    daily_wage REAL NOT NULL,
    location TEXT NOT NULL,
    employer_name TEXT NOT NULL,
    employer_phone TEXT NOT NULL,
    posted_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    is_urgent INTEGER DEFAULT 0,
    shift TEXT DEFAULT 'Full Day (8 hrs)',
    openings INTEGER DEFAULT 1,
    perks TEXT DEFAULT 'Meals Provided',
    status TEXT DEFAULT 'ACTIVE' -- ACTIVE, FILLED, COMPLETED, CANCELLED
);

-- Table: workers
CREATE TABLE IF NOT EXISTS workers (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL,
    phone TEXT NOT NULL UNIQUE,
    trade_skill TEXT NOT NULL,
    location TEXT NOT NULL,
    expected_daily_wage REAL NOT NULL,
    experience_years INTEGER DEFAULT 0,
    rating REAL DEFAULT 5.0,
    is_verified INTEGER DEFAULT 1
);

-- Table: job_applications
CREATE TABLE IF NOT EXISTS job_applications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    job_id INTEGER NOT NULL,
    worker_name TEXT NOT NULL,
    worker_phone TEXT NOT NULL,
    worker_skill TEXT,
    applied_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    status TEXT DEFAULT 'APPLIED', -- APPLIED, ACCEPTED, REJECTED, CONNECTED
    FOREIGN KEY (job_id) REFERENCES jobs(id) ON DELETE CASCADE
);

-- Indexes for high-speed localized filtering
CREATE INDEX IF NOT EXISTS idx_jobs_category ON jobs(trade_category);
CREATE INDEX IF NOT EXISTS idx_jobs_location ON jobs(location);
CREATE INDEX IF NOT EXISTS idx_jobs_status ON jobs(status);
CREATE INDEX IF NOT EXISTS idx_workers_skill ON workers(trade_skill);
CREATE INDEX IF NOT EXISTS idx_applications_job ON job_applications(job_id);
