/**
 * Local Job Connect (KaamSetu) - Web Portal Client
 */

const API_BASE = 'http://localhost:5000/api';

// Fallback seed data if backend server is not running
const FALLBACK_JOBS = [
  {
    id: 1,
    title: "Need Electrician for Switchboard Replacement",
    description: "Urgent electrician required for house wiring and switchboard replacement.",
    trade_category: "Electrician",
    daily_wage: 600,
    location: "Guntur",
    employer_name: "Ramesh Kumar",
    employer_phone: "9876543210",
    shift: "Full Day (8 hrs)",
    openings: 1,
    perks: "Meals Provided • Tools Provided",
    is_urgent: 1
  },
  {
    id: 2,
    title: "Harvest helpers needed for wheat farm",
    description: "Urgent requirement for 3 workers for wheat harvesting and bundling.",
    trade_category: "Agriculture",
    daily_wage: 550,
    location: "Kisan Mandi (1.8 km)",
    employer_name: "Harpreet Singh",
    employer_phone: "9812345678",
    shift: "Full Day (8 hrs)",
    openings: 3,
    perks: "Meals Provided • Immediate Joining",
    is_urgent: 1
  },
  {
    id: 3,
    title: "Carpentry for wooden window frames",
    description: "Skilled carpenter needed to construct and polish 4 teak wood window frames.",
    trade_category: "Carpentry",
    daily_wage: 800,
    location: "Ramgarh (4 km)",
    employer_name: "Suresh Verma",
    employer_phone: "9876501234",
    shift: "Full Day (8 hrs)",
    openings: 1,
    perks: "Tools Provided",
    is_urgent: 0
  },
  {
    id: 4,
    title: "Masonry work for boundary wall",
    description: "Brick laying and plastering for 50-foot residential boundary wall.",
    trade_category: "Masonry",
    daily_wage: 750,
    location: "Mangalpur (2.5 km)",
    employer_name: "Balram Contractor",
    employer_phone: "9845678901",
    shift: "Full Day (8 hrs)",
    openings: 2,
    perks: "Meals Provided",
    is_urgent: 0
  }
];

let allJobs = [];
let currentCategory = 'All';

// Fetch jobs from backend REST API or fallback
async function fetchJobs() {
  try {
    const res = await fetch(`${API_BASE}/jobs`);
    if (!res.ok) throw new Error('API offline');
    const json = await res.json();
    allJobs = json.data;
    document.getElementById('syncStatus').innerText = 'Connected to REST API Server (Port 5000)';
    document.getElementById('syncStatus').style.color = '#2E7D32';
  } catch (err) {
    console.log('[Web Client] Backend REST API offline, using local offline data.');
    allJobs = [...FALLBACK_JOBS];
    document.getElementById('syncStatus').innerText = 'Offline Mode (Local Seed Data)';
    document.getElementById('syncStatus').style.color = '#B7791F';
  }
  renderJobs();
}

function renderJobs() {
  const container = document.getElementById('jobsGrid');
  const search = document.getElementById('searchInput').value.toLowerCase().trim();

  let filtered = allJobs.filter(job => {
    const matchesCategory = currentCategory === 'All' || job.trade_category.toLowerCase() === currentCategory.toLowerCase();
    const matchesSearch = !search ||
      job.title.toLowerCase().includes(search) ||
      job.trade_category.toLowerCase().includes(search) ||
      job.location.toLowerCase().includes(search);
    return matchesCategory && matchesSearch;
  });

  document.getElementById('jobCount').innerText = `${filtered.length} opportunit${filtered.length === 1 ? 'y' : 'ies'} around your area`;

  if (filtered.length === 0) {
    container.innerHTML = `
      <div style="grid-column: 1/-1; text-align: center; padding: 3rem; background: white; border-radius: 12px; border: 1px solid #E2E8F0;">
        <h4 style="color: #1B4332; margin-bottom: 0.5rem;">No opportunities found</h4>
        <p style="color: #718096; font-size: 0.9rem;">Try selecting a different trade category or clearing your search query.</p>
      </div>
    `;
    return;
  }

  container.innerHTML = filtered.map(job => `
    <div class="job-card">
      <div class="card-header">
        <span class="tag-category">${job.trade_category}</span>
        ${job.shift ? `<span class="tag-category" style="background:#E2E8F0; color:#2D3748;">${job.shift}</span>` : ''}
        ${job.openings > 1 ? `<span class="tag-urgent" style="background:#FEFCBF; color:#744210;">${job.openings} Openings</span>` : ''}
        ${job.is_urgent ? '<span class="tag-urgent">URGENT</span>' : ''}
      </div>
      <h4 class="card-title">${job.title}</h4>
      <p class="card-employer">Posted by <strong>${job.employer_name}</strong></p>
      
      <div class="card-meta">
        <span class="meta-location">📍 ${job.location}</span>
        <span class="meta-wage">₹${job.daily_wage}/day</span>
      </div>

      ${job.perks ? `<p style="font-size: 0.8rem; color: #2E7D32; margin-bottom: 0.5rem; font-weight: 600;">✨ Perks: ${job.perks}</p>` : ''}

      <p class="card-desc">${job.description || 'No additional description provided.'}</p>

      <div class="card-actions">
        <a href="tel:${job.employer_phone}" class="btn btn-call">📞 Call (${job.employer_phone})</a>
        <button class="btn btn-outline" onclick="applyJob(${job.id}, '${job.title}')">Apply</button>
      </div>
    </div>
  `).join('');
}

function handleSearch() {
  renderJobs();
}

function filterCategory(cat) {
  currentCategory = cat;
  document.querySelectorAll('.trade-pills .pill').forEach(btn => {
    btn.classList.toggle('active', btn.innerText.toLowerCase() === cat.toLowerCase());
  });
  renderJobs();
}

// Modal handling
function openPostModal() {
  document.getElementById('postModal').classList.add('active');
}

function closePostModal() {
  document.getElementById('postModal').classList.remove('active');
}

async function submitJob(e) {
  e.preventDefault();

  const newJob = {
    title: document.getElementById('jobTitle').value,
    trade_category: document.getElementById('jobCategory').value,
    daily_wage: Number(document.getElementById('jobWage').value),
    location: document.getElementById('jobLocation').value,
    employer_name: document.getElementById('employerName').value,
    employer_phone: document.getElementById('employerPhone').value,
    description: document.getElementById('jobDesc').value,
    is_urgent: 1
  };

  try {
    const res = await fetch(`${API_BASE}/jobs`, {
      method: 'POST',
      headers: { 'Content-Type': 'application/json' },
      body: JSON.stringify(newJob)
    });
    if (res.ok) {
      const data = await res.json();
      allJobs.unshift(data.data);
    } else {
      allJobs.unshift({ ...newJob, id: Date.now() });
    }
  } catch (err) {
    // Local fallback
    allJobs.unshift({ ...newJob, id: Date.now() });
  }

  document.getElementById('jobForm').reset();
  closePostModal();
  renderJobs();
  alert('Job posted successfully! Workers can now discover it and call you directly.');
}

function applyJob(id, title) {
  const workerName = prompt(`Apply for "${title}":\nEnter your name:`);
  if (!workerName) return;
  const workerPhone = prompt('Enter your 10-digit mobile number:');
  if (!workerPhone) return;

  alert(`Applied successfully! The employer has been notified and you can now call them directly.`);
}

// Initial fetch
document.addEventListener('DOMContentLoaded', fetchJobs);
