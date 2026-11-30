/**
 * Local Job Connect (KaamSetu) - REST API Backend Server
 * Provides endpoints for jobs, workers, applications, and multi-device cloud synchronization.
 */

const express = require('express');
const cors = require('cors');
const fs = require('fs');
const path = require('path');

const app = express();
const PORT = process.env.PORT || 5000;

app.use(cors());
app.use(express.json());

// Load initial seed data
const seedPath = path.join(__dirname, 'database', 'seed_data.json');
let dbData = { jobs: [], workers: [], job_applications: [] };

try {
  if (fs.existsSync(seedPath)) {
    dbData = JSON.parse(fs.readFileSync(seedPath, 'utf8'));
    console.log(`[DB] Loaded ${dbData.jobs.length} jobs and ${dbData.workers.length} workers from seed data.`);
  }
} catch (err) {
  console.error('[DB] Failed to load seed data:', err.message);
}

// ----------------------------------------------------------------------------
// Health Check Endpoint
// ----------------------------------------------------------------------------
app.get('/api/health', (req, res) => {
  res.json({
    status: 'ONLINE',
    service: 'Local Job Connect REST API',
    version: '1.0.0',
    timestamp: new Date().toISOString(),
    stats: {
      active_jobs: dbData.jobs.filter(j => j.status === 'ACTIVE').length,
      registered_workers: dbData.workers.length,
      applications: dbData.job_applications.length
    }
  });
});

// ----------------------------------------------------------------------------
// Jobs Endpoints
// ----------------------------------------------------------------------------

// GET /api/jobs (supports ?category=..., ?location=..., ?search=...)
app.get('/api/jobs', (req, res) => {
  let results = [...dbData.jobs];
  const { category, location, search, status } = req.query;

  if (status) {
    results = results.filter(j => j.status.toLowerCase() === status.toLowerCase());
  }
  if (category) {
    results = results.filter(j => j.trade_category.toLowerCase() === category.toLowerCase());
  }
  if (location) {
    results = results.filter(j => j.location.toLowerCase().includes(location.toLowerCase()));
  }
  if (search) {
    const q = search.toLowerCase();
    results = results.filter(j =>
      j.title.toLowerCase().includes(q) ||
      j.trade_category.toLowerCase().includes(q) ||
      j.location.toLowerCase().includes(q) ||
      (j.description && j.description.toLowerCase().includes(q))
    );
  }

  res.json({
    success: true,
    count: results.length,
    data: results
  });
});

// GET /api/jobs/:id
app.get('/api/jobs/:id', (req, res) => {
  const jobId = parseInt(req.params.id, 10);
  const job = dbData.jobs.find(j => j.id === jobId);

  if (!job) {
    return res.status(404).json({ success: false, error: 'Job opportunity not found' });
  }

  const applications = dbData.job_applications.filter(a => a.job_id === jobId);
  res.json({
    success: true,
    data: {
      ...job,
      applications
    }
  });
});

// POST /api/jobs (Employer posts a new job)
app.post('/api/jobs', (req, res) => {
  const { title, trade_category, daily_wage, location, employer_name, employer_phone, description, is_urgent, shift, openings, perks } = req.body;

  if (!title || !trade_category || !daily_wage || !location || !employer_name || !employer_phone) {
    return res.status(400).json({
      success: false,
      error: 'Missing required fields: title, trade_category, daily_wage, location, employer_name, employer_phone'
    });
  }

  const newJob = {
    id: dbData.jobs.length ? Math.max(...dbData.jobs.map(j => j.id)) + 1 : 1,
    title: String(title).trim(),
    description: description ? String(description).trim() : '',
    trade_category: String(trade_category).trim(),
    daily_wage: Number(daily_wage),
    location: String(location).trim(),
    employer_name: String(employer_name).trim(),
    employer_phone: String(employer_phone).trim(),
    posted_date: new Date().toISOString(),
    is_urgent: is_urgent ? 1 : 0,
    shift: shift ? String(shift).trim() : 'Full Day (8 hrs)',
    openings: openings ? Number(openings) : 1,
    perks: perks ? String(perks).trim() : 'Meals Provided',
    status: 'ACTIVE'
  };

  dbData.jobs.unshift(newJob);

  res.status(201).json({
    success: true,
    message: 'Job opportunity created successfully',
    data: newJob
  });
});

// ----------------------------------------------------------------------------
// Workers Endpoints (Talent Directory)
// ----------------------------------------------------------------------------

// GET /api/workers
app.get('/api/workers', (req, res) => {
  let workers = [...dbData.workers];
  const { skill, location } = req.query;

  if (skill) {
    workers = workers.filter(w => w.trade_skill.toLowerCase() === skill.toLowerCase());
  }
  if (location) {
    workers = workers.filter(w => w.location.toLowerCase().includes(location.toLowerCase()));
  }

  res.json({
    success: true,
    count: workers.length,
    data: workers
  });
});

// ----------------------------------------------------------------------------
// Job Applications Endpoints
// ----------------------------------------------------------------------------

// POST /api/applications (Worker applies for a job)
app.post('/api/applications', (req, res) => {
  const { job_id, worker_name, worker_phone, worker_skill } = req.body;

  if (!job_id || !worker_name || !worker_phone) {
    return res.status(400).json({
      success: false,
      error: 'Missing required fields: job_id, worker_name, worker_phone'
    });
  }

  const targetJob = dbData.jobs.find(j => j.id === parseInt(job_id, 10));
  if (!targetJob) {
    return res.status(404).json({ success: false, error: 'Job not found' });
  }

  const newApplication = {
    id: dbData.job_applications.length ? Math.max(...dbData.job_applications.map(a => a.id)) + 1 : 1,
    job_id: targetJob.id,
    worker_name: String(worker_name).trim(),
    worker_phone: String(worker_phone).trim(),
    worker_skill: worker_skill || targetJob.trade_category,
    applied_date: new Date().toISOString(),
    status: 'APPLIED'
  };

  dbData.job_applications.unshift(newApplication);

  res.status(201).json({
    success: true,
    message: 'Application submitted successfully',
    data: newApplication,
    employer_contact: {
      name: targetJob.employer_name,
      phone: targetJob.employer_phone
    }
  });
});

// GET /api/applications/worker/:phone (Get applications by worker phone)
app.get('/api/applications/worker/:phone', (req, res) => {
  const phone = req.params.phone;
  const applications = dbData.job_applications.filter(a => a.worker_phone === phone);

  // Join with job details
  const enriched = applications.map(app => {
    const job = dbData.jobs.find(j => j.id === app.job_id);
    return {
      ...app,
      job: job || null
    };
  });

  res.json({
    success: true,
    count: enriched.length,
    data: enriched
  });
});

// Start Server
app.listen(PORT, () => {
  console.log(`====================================================`);
  console.log(`Local Job Connect (KaamSetu) Backend Server Online`);
  console.log(`Port: ${PORT}`);
  console.log(`Health: http://localhost:${PORT}/api/health`);
  console.log(`Jobs API: http://localhost:${PORT}/api/jobs`);
  console.log(`Workers API: http://localhost:${PORT}/api/workers`);
  console.log(`====================================================`);
});
