const AUTH_URL = import.meta.env.VITE_AUTH_URL || 'http://localhost:8081';
const API_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

function getToken() {
  return localStorage.getItem('devtrack_token');
}

async function request(baseUrl, endpoint, options = {}) {
  const token = getToken();
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  if (token) {
    headers['Authorization'] = `Bearer ${token}`;
  }

  const response = await fetch(`${baseUrl}${endpoint}`, {
    ...options,
    headers,
  });

  if (response.status === 401) {
    localStorage.removeItem('devtrack_token');
    localStorage.removeItem('devtrack_username');
    window.location.reload();
    throw new Error('Session expired. Please login again.');
  }

  if (!response.ok) {
    const error = await response.json().catch(() => ({ error: 'Something went wrong' }));
    throw new Error(error.error || error.message || 'Request failed');
  }

  if (response.status === 204) return null;
  return response.json();
}

// Auth API
export const authApi = {
  register: (username, password) =>
    request(AUTH_URL, '/api/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  login: (username, password) =>
    request(AUTH_URL, '/api/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),
};

// Sprint API
export const sprintApi = {
  getAll: () => request(API_URL, '/api/sprints'),

  create: (data) =>
    request(API_URL, '/api/sprints', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  getProgress: (sprintId, strategy = 'simple') =>
    request(API_URL, `/api/sprints/${sprintId}/progress?strategy=${strategy}`),

  getTasks: (sprintId) =>
    request(API_URL, `/api/sprints/${sprintId}/tasks`),
};

// Task API
export const taskApi = {
  create: (data) =>
    request(API_URL, '/api/tasks', {
      method: 'POST',
      body: JSON.stringify(data),
    }),

  updateStatus: (taskId, newStatus) =>
    request(API_URL, `/api/tasks/${taskId}/status`, {
      method: 'PATCH',
      body: JSON.stringify({ newStatus }),
    }),

  getHistory: (taskId) =>
    request(API_URL, `/api/tasks/${taskId}/history`),

  delete: (taskId) =>
    request(API_URL, `/api/tasks/${taskId}`, {
      method: 'DELETE',
    }),
};
