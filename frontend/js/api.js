/**
 * ScholarSpot API Client
 * Handles all REST API communication with JWT authentication
 * Includes DEMO MODE fallback when backend is not running
 */
const API_BASE = window.location.hostname === 'localhost' || window.location.hostname === '127.0.0.1'
  ? 'http://localhost:8080'
  : '';

const ML_API_BASE = 'http://localhost:5000';

// ============================================================
// DEMO MODE - Works without backend (for testing/presentation)
// ============================================================
let DEMO_MODE = false;

const DEMO_USERS = {
  'john@university.edu': {
    id: 1, name: 'John Doe', email: 'john@university.edu', role: 'STUDENT',
    password: 'student123',
    student: {
      id: 1, course: 'B.Tech', gpa: 8.5, category: 'General',
      income: 300000, location: 'Maharashtra', year: 3
    }
  },
  'admin@scholarspot.ai': {
    id: 2, name: 'Admin User', email: 'admin@scholarspot.ai', role: 'ADMIN',
    password: 'admin123'
  }
};

const DEMO_SCHOLARSHIPS = [
  { id: 1, name: 'National Merit Scholarship', provider: 'Government of India', amount: 50000, deadline: '2026-06-30', category: 'Merit', minGpa: 8.0, maxIncome: 800000, course: 'B.Tech', status: 'ACTIVE', description: 'For outstanding academic performers in engineering.' },
  { id: 2, name: 'SC/ST Scholarship', provider: 'Ministry of Social Justice', amount: 75000, deadline: '2026-05-15', category: 'SC', minGpa: 6.0, maxIncome: 250000, course: 'All', status: 'ACTIVE', description: 'Financial aid for SC/ST category students.' },
  { id: 3, name: 'Women in STEM Fellowship', provider: 'DST India', amount: 100000, deadline: '2026-07-31', category: 'General', minGpa: 7.5, maxIncome: 600000, course: 'B.Tech', status: 'ACTIVE', description: 'Encouraging women participation in STEM fields.' },
  { id: 4, name: 'Minority Community Scholarship', provider: 'MOMA', amount: 30000, deadline: '2026-04-30', category: 'Minority', minGpa: 5.0, maxIncome: 200000, course: 'All', status: 'ACTIVE', description: 'For students from minority communities.' },
  { id: 5, name: 'Post-Graduate Research Grant', provider: 'UGC', amount: 200000, deadline: '2026-08-15', category: 'Merit', minGpa: 8.5, maxIncome: 1000000, course: 'M.Tech', status: 'ACTIVE', description: 'Research funding for postgraduate students.' },
  { id: 6, name: 'OBC Pre-Matric Scholarship', provider: 'State Government', amount: 25000, deadline: '2026-03-31', category: 'OBC', minGpa: 5.5, maxIncome: 300000, course: 'All', status: 'ACTIVE', description: 'Financial assistance for OBC students.' },
  { id: 7, name: 'EWS Engineering Scholarship', provider: 'AICTE', amount: 60000, deadline: '2026-09-30', category: 'EWS', minGpa: 7.0, maxIncome: 400000, course: 'B.Tech', status: 'ACTIVE', description: 'Support for economically weaker section engineering students.' },
  { id: 8, name: 'Doctoral Fellowship', provider: 'CSIR', amount: 350000, deadline: '2026-12-31', category: 'Merit', minGpa: 9.0, maxIncome: 0, course: 'PhD', status: 'ACTIVE', description: 'Full fellowship for doctoral research.' }
];

let DEMO_REGISTERED_USERS = {};
let DEMO_APPLICATIONS = [];
let DEMO_NOTIFICATIONS = [
  { id: 1, message: 'Welcome to ScholarSpot! Complete your profile to get personalized recommendations.', type: 'INFO', read: false, createdAt: new Date().toISOString() },
  { id: 2, message: 'New scholarship deadline approaching: National Merit Scholarship (June 30, 2026)', type: 'DEADLINE', read: false, createdAt: new Date().toISOString() },
  { id: 3, message: '3 new scholarships match your profile. Check Recommendations!', type: 'RECOMMENDATION', read: true, createdAt: new Date().toISOString() }
];
let DEMO_DOCUMENTS = [];

function demoResponse(endpoint, method, body) {
  // AUTH
  if (endpoint === '/api/auth/register' && method === 'POST') {
    if (DEMO_USERS[body.email] || DEMO_REGISTERED_USERS[body.email]) {
      throw new Error('Email already registered.');
    }
    const newUser = {
      id: Date.now(), name: body.name, email: body.email, role: 'STUDENT',
      password: body.password,
      student: { id: Date.now(), course: body.course, gpa: body.gpa, category: body.category, income: body.income, location: body.location }
    };
    DEMO_REGISTERED_USERS[body.email] = newUser;
    return { message: 'Registration successful', user: { id: newUser.id, name: newUser.name, email: newUser.email, role: 'STUDENT' } };
  }

  if (endpoint === '/api/auth/login' && method === 'POST') {
    const user = DEMO_USERS[body.email] || DEMO_REGISTERED_USERS[body.email];
    if (!user || user.password !== body.password) {
      throw new Error('Invalid email or password.');
    }
    return {
      token: 'demo_jwt_' + btoa(body.email) + '_' + Date.now(),
      user: { id: user.id, name: user.name, email: user.email, role: user.role }
    };
  }

  // STUDENT PROFILE
  if (endpoint === '/api/students/profile' && method === 'GET') {
    const user = getCurrentDemoUser();
    return user ? { ...user, ...user.student } : DEMO_USERS['john@university.edu'].student;
  }
  if (endpoint === '/api/students/profile' && method === 'PUT') {
    return { message: 'Profile updated successfully', ...body };
  }

  // SCHOLARSHIPS
  if (endpoint === '/api/scholarships' && method === 'GET') {
    return DEMO_SCHOLARSHIPS;
  }
  if (endpoint.match(/\/api\/scholarships\/\d+/) && method === 'GET') {
    const id = parseInt(endpoint.split('/').pop());
    return DEMO_SCHOLARSHIPS.find(s => s.id === id) || DEMO_SCHOLARSHIPS[0];
  }

  // APPLICATIONS
  if (endpoint === '/api/applications' && method === 'POST') {
    const app = { id: Date.now(), scholarshipId: body.scholarshipId, status: 'PENDING', matchScore: Math.floor(Math.random() * 30 + 70), appliedDate: new Date().toISOString(), ...body };
    DEMO_APPLICATIONS.push(app);
    return { message: 'Application submitted successfully', application: app };
  }
  if (endpoint === '/api/applications' && method === 'GET') {
    return DEMO_APPLICATIONS.length > 0 ? DEMO_APPLICATIONS : [
      { id: 1, scholarshipName: 'National Merit Scholarship', status: 'PENDING', matchScore: 87, appliedDate: '2026-02-15' },
      { id: 2, scholarshipName: 'EWS Engineering Scholarship', status: 'APPROVED', matchScore: 92, appliedDate: '2026-01-20' }
    ];
  }

  // ELIGIBILITY
  if (endpoint === '/api/eligibility/check' && method === 'POST') {
    return { eligible: true, confidence: 0.85, reasons: ['GPA meets minimum', 'Income within range', 'Category matches'] };
  }

  // RECOMMENDATIONS
  if (endpoint.startsWith('/api/recommendations')) {
    return DEMO_SCHOLARSHIPS.slice(0, 5).map(s => ({
      ...s, matchScore: Math.floor(Math.random() * 25 + 75), recommendation: 'Strong match based on your profile'
    }));
  }

  // DOCUMENTS
  if (endpoint === '/api/documents' && method === 'GET') {
    return DEMO_DOCUMENTS;
  }

  // NOTIFICATIONS
  if (endpoint === '/api/notifications' && method === 'GET') {
    return DEMO_NOTIFICATIONS;
  }
  if (endpoint === '/api/notifications/unread') {
    return { count: DEMO_NOTIFICATIONS.filter(n => !n.read).length };
  }
  if (endpoint.match(/\/api\/notifications\/\d+\/read/)) {
    const id = parseInt(endpoint.split('/')[3]);
    const n = DEMO_NOTIFICATIONS.find(x => x.id === id);
    if (n) n.read = true;
    return { message: 'Marked as read' };
  }
  if (endpoint === '/api/notifications/read-all') {
    DEMO_NOTIFICATIONS.forEach(n => n.read = true);
    return { message: 'All marked as read' };
  }

  // ANALYTICS
  if (endpoint === '/api/analytics/overview') {
    return { totalStudents: 156, totalScholarships: 8, totalApplications: 423, approvalRate: 68.5, totalAmount: 890000, activeScholarships: 8 };
  }
  if (endpoint === '/api/analytics/category-stats') {
    return [
      { category: 'General', count: 45 }, { category: 'OBC', count: 38 },
      { category: 'SC', count: 28 }, { category: 'ST', count: 15 },
      { category: 'EWS', count: 20 }, { category: 'Minority', count: 10 }
    ];
  }
  if (endpoint === '/api/analytics/applications') {
    return [
      { id: 1, studentName: 'John Doe', scholarshipName: 'National Merit', status: 'PENDING', matchScore: 87 },
      { id: 2, studentName: 'Jane Smith', scholarshipName: 'Women in STEM', status: 'APPROVED', matchScore: 92 },
      { id: 3, studentName: 'Rahul Kumar', scholarshipName: 'OBC Scholarship', status: 'PENDING', matchScore: 78 }
    ];
  }

  // CHATBOT
  if (endpoint === '/api/chatbot/ask') {
    const q = (body.message || body.question || '').toLowerCase();
    let answer = "I'm ScholarSpot AI assistant. I can help you with scholarship queries, eligibility checks, and application guidance. Try asking about available scholarships, your eligibility, or how to apply!";
    if (q.includes('scholarship')) answer = 'We have 8+ active scholarships. Visit the Scholarships page for AI-powered recommendations tailored to your profile!';
    if (q.includes('eligible') || q.includes('eligibility')) answer = 'Our AI checks your GPA, income, category, and course against scholarship criteria. Go to Scholarships page and click "Check Eligibility" on any scholarship.';
    if (q.includes('apply') || q.includes('application')) answer = 'To apply: 1) Complete your profile, 2) Upload required documents, 3) Go to Scholarships page, 4) Click "Apply" on matching scholarships.';
    if (q.includes('document') || q.includes('upload')) answer = 'Upload documents on the Documents page. Our OCR system auto-verifies content. Supported: PDF, JPG, PNG (max 10MB).';
    if (q.includes('deadline')) answer = 'Upcoming deadlines: OBC Scholarship (Mar 31), Minority Scholarship (Apr 30), SC/ST Scholarship (May 15), National Merit (Jun 30).';
    return { response: answer };
  }

  // Default
  return { message: 'OK', status: 'success' };
}

function getCurrentDemoUser() {
  try {
    return JSON.parse(localStorage.getItem('scholarspot_user'));
  } catch { return null; }
}

// ============================================================
// MAIN API CLIENT
// ============================================================
const API = {
  async request(method, url, body = null, isML = false) {
    // Try real backend first, fallback to demo mode
    if (DEMO_MODE) {
      return demoResponse(url, method, body);
    }

    const base = isML ? ML_API_BASE : API_BASE;
    const headers = { 'Content-Type': 'application/json' };
    const token = localStorage.getItem('scholarspot_token');
    if (token) headers['Authorization'] = 'Bearer ' + token;

    const config = { method, headers };
    if (body) config.body = JSON.stringify(body);

    try {
      const res = await fetch(base + url, config);
      if (res.status === 401) {
        localStorage.removeItem('scholarspot_token');
        localStorage.removeItem('scholarspot_user');
        window.location.href = 'login.html';
        return;
      }
      const data = await res.json();
      if (!res.ok) throw new Error(data.message || 'Request failed');
      return data;
    } catch (err) {
      // Auto-switch to demo mode if backend is unreachable
      if (err.message === 'Failed to fetch' || err.name === 'TypeError') {
        console.warn('⚠️ Backend not available. Switching to DEMO MODE.');
        DEMO_MODE = true;
        showDemoBanner();
        return demoResponse(url, method, body);
      }
      console.error('API Error:', err);
      throw err;
    }
  },

  get(url) { return this.request('GET', url); },
  post(url, body) { return this.request('POST', url, body); },
  put(url, body) { return this.request('PUT', url, body); },
  delete(url) { return this.request('DELETE', url); },

  // ML Service endpoints
  ml: {
    checkEligibility(data) { return API.request('POST', '/api/ml/eligibility', data, true); },
    predict(data) { return API.request('POST', '/api/ml/predict', data, true); },
    recommend(data) { return API.request('POST', '/api/ml/recommend', data, true); },
    ocr(formData) {
      if (DEMO_MODE) {
        return Promise.resolve({ success: true, text: 'Document text extracted successfully (demo)', verified: true, confidence: 0.92 });
      }
      return fetch(ML_API_BASE + '/api/ml/ocr', {
        method: 'POST',
        body: formData
      }).then(r => r.json());
    }
  },

  // File upload
  async uploadFile(url, file, type) {
    if (DEMO_MODE) {
      const doc = { id: Date.now(), filename: file.name, type: type, status: 'VERIFIED', ocrResult: 'Document verified (demo)', uploadedAt: new Date().toISOString() };
      DEMO_DOCUMENTS.push(doc);
      return doc;
    }
    const formData = new FormData();
    formData.append('file', file);
    formData.append('type', type);
    const headers = {};
    const token = localStorage.getItem('scholarspot_token');
    if (token) headers['Authorization'] = 'Bearer ' + token;
    const res = await fetch(API_BASE + url, { method: 'POST', headers, body: formData });
    return res.json();
  }
};

// Show a small banner when running in demo mode
function showDemoBanner() {
  if (document.getElementById('demo-banner')) return;
  const banner = document.createElement('div');
  banner.id = 'demo-banner';
  banner.innerHTML = '🎓 <strong>DEMO MODE</strong> — Backend not running. Using simulated data for preview. <a href="javascript:void(0)" onclick="this.parentElement.remove()" style="color:inherit;margin-left:12px;text-decoration:underline;">✕ Dismiss</a>';
  banner.style.cssText = 'position:fixed;top:0;left:0;right:0;z-index:99999;background:linear-gradient(135deg,#f59e0b,#d97706);color:#fff;text-align:center;padding:10px 20px;font-size:0.85rem;font-family:Inter,system-ui,sans-serif;box-shadow:0 2px 8px rgba(0,0,0,0.15);';
  document.body.prepend(banner);
}
