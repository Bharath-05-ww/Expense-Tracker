const API_BASE = 'http://localhost:8080';
const ACCESS_TOKEN_KEY = 'accessToken';
const REFRESH_TOKEN_KEY = 'refreshToken';

// Clear legacy persisted tokens from localStorage (one-time compatibility)
try {
  localStorage.removeItem(ACCESS_TOKEN_KEY);
  localStorage.removeItem(REFRESH_TOKEN_KEY);
} catch (_) {}

function getAccessToken() {
  return sessionStorage.getItem(ACCESS_TOKEN_KEY);
}

function getRefreshToken() {
  return sessionStorage.getItem(REFRESH_TOKEN_KEY);
}

function setTokens(tokens) {
  if (!tokens) return;
  if (tokens.accessToken) sessionStorage.setItem(ACCESS_TOKEN_KEY, tokens.accessToken);
  if (tokens.refreshToken) sessionStorage.setItem(REFRESH_TOKEN_KEY, tokens.refreshToken);
}

function clearTokens() {
  sessionStorage.removeItem(ACCESS_TOKEN_KEY);
  sessionStorage.removeItem(REFRESH_TOKEN_KEY);
}

async function tryRefresh() {
  const rt = getRefreshToken();
  if (!rt) return false;
  const res = await fetch(`${API_BASE}/auth/refresh`, {
    method: 'POST',
    headers: { 'Content-Type': 'application/json' },
    body: JSON.stringify({ refreshToken: rt })
  });
  if (!res.ok) return false;
  const data = await res.json();
  if (data && data.accessToken) {
    setTokens({ accessToken: data.accessToken });
    return true;
  }
  return false;
}

function redirectToLogin() {
  if (!location.pathname.endsWith('Login.html')) {
    location.href = 'Login.html';
  }
}

function requireAuth() {
  const token = getAccessToken();
  if (!token) redirectToLogin();
  return !!token;
}

async function apiFetch(path, options = {}) {
  const url = path.startsWith('http') ? path : `${API_BASE}${path}`;
  const headers = new Headers(options.headers || {});
  const token = getAccessToken();
  if (token) headers.set('Authorization', `Bearer ${token}`);
  if (!headers.has('Content-Type') && options.body && !(options.body instanceof FormData)) {
    headers.set('Content-Type', 'application/json');
  }
  let res = await fetch(url, { ...options, headers });
  if (res.status !== 401) return res;

  const refreshed = await tryRefresh();
  if (!refreshed) {
    clearTokens();
    redirectToLogin();
    throw new Error('Unauthorized');
  }

  const headers2 = new Headers(options.headers || {});
  const token2 = getAccessToken();
  if (token2) headers2.set('Authorization', `Bearer ${token2}`);
  if (!headers2.has('Content-Type') && options.body && !(options.body instanceof FormData)) {
    headers2.set('Content-Type', 'application/json');
  }
  res = await fetch(url, { ...options, headers: headers2 });
  return res;
}

function logout() {
  clearTokens();
  redirectToLogin();
}

window.auth = {
  API_BASE,
  getAccessToken,
  getRefreshToken,
  setTokens,
  clearTokens,
  tryRefresh,
  requireAuth,
  apiFetch,
  logout
};
