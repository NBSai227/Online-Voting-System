// ============================================
// API UTILITY & SHARED FUNCTIONS
// ============================================

const API_BASE = 'http://localhost:8080/api';

// ---- Token Management ----
const Auth = {
  getToken: () => localStorage.getItem('vs_token'),
  getUser: () => {
    const u = localStorage.getItem('vs_user');
    return u ? JSON.parse(u) : null;
  },
  setSession: (token, user) => {
    localStorage.setItem('vs_token', token);
    localStorage.setItem('vs_user', JSON.stringify(user));
  },
  clearSession: () => {
    localStorage.removeItem('vs_token');
    localStorage.removeItem('vs_user');
  },
  isLoggedIn: () => !!localStorage.getItem('vs_token'),
  isAdmin: () => {
    const u = Auth.getUser();
    return u && u.role === 'admin';
  },
  requireLogin: (redirectTo = '../index.html') => {
    if (!Auth.isLoggedIn()) {
      window.location.href = redirectTo;
      return false;
    }
    return true;
  },
  requireAdmin: () => {
    if (!Auth.isAdmin()) {
      window.location.href = '../pages/voter-dashboard.html';
      return false;
    }
    return true;
  }
};

// ---- API Fetch Wrapper ----
async function apiCall(endpoint, options = {}) {
  const token = Auth.getToken();
  const headers = { 'Content-Type': 'application/json' };
  if (token) headers['Authorization'] = `Bearer ${token}`;

  const config = {
    ...options,
    headers: { ...headers, ...options.headers }
  };

  if (options.body && typeof options.body === 'object') {
    config.body = JSON.stringify(options.body);
  }

  try {
    const response = await fetch(`${API_BASE}${endpoint}`, config);
    const data = await response.json();

    if (response.status === 401 || response.status === 403) {
      if (endpoint !== '/auth/login' && endpoint !== '/auth/register') {
        Auth.clearSession();
        window.location.href = '../index.html';
        return null;
      }
    }
    return { ok: response.ok, status: response.status, data };
  } catch (err) {
    console.error(`API error [${endpoint}]:`, err);
    return { ok: false, data: { success: false, message: 'Network error. Check if the server is running.' } };
  }
}

// ---- Toast Notifications ----
function showToast(message, type = 'info') {
  let container = document.getElementById('toast-container');
  if (!container) {
    container = document.createElement('div');
    container.id = 'toast-container';
    container.className = 'toast-container';
    document.body.appendChild(container);
  }

  const icons = { success: '✅', error: '❌', info: 'ℹ️' };
  const toast = document.createElement('div');
  toast.className = `toast toast-${type}`;
  toast.innerHTML = `<span>${icons[type] || 'ℹ️'}</span><span>${message}</span>`;
  container.appendChild(toast);

  setTimeout(() => {
    toast.style.animation = 'slideIn 0.25s ease reverse';
    setTimeout(() => toast.remove(), 250);
  }, 3500);
}

// ---- Format Dates ----
function formatDate(dateStr) {
  if (!dateStr) return '—';
  return new Date(dateStr).toLocaleString('en-IN', {
    day: '2-digit', month: 'short', year: 'numeric',
    hour: '2-digit', minute: '2-digit'
  });
}

function formatDateInput(dateStr) {
  if (!dateStr) return '';
  const d = new Date(dateStr);
  const pad = n => String(n).padStart(2, '0');
  return `${d.getFullYear()}-${pad(d.getMonth()+1)}-${pad(d.getDate())}T${pad(d.getHours())}:${pad(d.getMinutes())}`;
}

// ---- Render Navbar ----
function renderNavbar(title = 'VoteSecure') {
  const user = Auth.getUser();
  const navbar = document.getElementById('navbar');
  if (!navbar || !user) return;

  const dashLink = user.role === 'admin' ? 'admin-dashboard.html' : 'voter-dashboard.html';

  navbar.innerHTML = `
    <a href="${dashLink}" class="navbar-brand">
      <div class="logo-icon">🗳️</div>
      <span>VoteSecure</span>
    </a>
    <div class="navbar-right">
      <span class="navbar-user">Welcome, <strong>${user.name}</strong></span>
      <button class="btn btn-secondary btn-sm" onclick="logout()">Logout</button>
    </div>
  `;
}

function logout() {
  Auth.clearSession();
  window.location.href = '../index.html';
}

// ---- Render Election Status Badge ----
function statusBadge(status) {
  const map = {
    active: '<span class="badge badge-active">● Active</span>',
    upcoming: '<span class="badge badge-upcoming">◷ Upcoming</span>',
    ended: '<span class="badge badge-ended">◼ Ended</span>'
  };
  return map[status] || `<span class="badge">${status}</span>`;
}

// ---- Get initials ----
function initials(name) {
  return name.split(' ').map(w => w[0]).join('').toUpperCase().slice(0, 2);
}

// ---- Show/Hide Modal ----
function openModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.add('open');
}
function closeModal(id) {
  const m = document.getElementById(id);
  if (m) m.classList.remove('open');
}
