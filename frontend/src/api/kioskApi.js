const BASE = '/api';

let authToken = localStorage.getItem('bk_token') || '';

export function setAuthToken(token) {
  authToken = token;
  if (token) localStorage.setItem('bk_token', token);
  else localStorage.removeItem('bk_token');
}

export function getAuthToken() {
  return authToken;
}

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json' };
  if (authToken) headers['Authorization'] = `Bearer ${authToken}`;

  const res = await fetch(BASE + path, {
    headers,
    ...options,
  });
  if (res.status === 401 || res.status === 403) {
    throw new Error('Unauthorized');
  }
  if (!res.ok) {
    let msg = `HTTP ${res.status}`;
    try {
      const data = await res.json();
      msg = data.error || data.message || msg;
    } catch {}
    throw new Error(msg);
  }
  if (res.status === 204) return null;
  return res.json();
}

export const api = {
  getCategories: () => request('/menu/categories'),
  getItems: (categoryId) => request(`/menu/categories/${categoryId}/items`),
  createOrder: (items) =>
    request('/orders', { method: 'POST', body: JSON.stringify({ items }) }),
  getOrder: (orderNumber) => request(`/orders/${orderNumber}`),
  pay: (orderNumber, method) =>
    request(`/orders/${orderNumber}/pay`, {
      method: 'POST',
      body: JSON.stringify({ method }),
    }),
  kitchenQueue: (status) => request(`/kitchen/orders?status=${status}`),
  updateStatus: (id, status) =>
    request(`/kitchen/orders/${id}/status?status=${status}`, { method: 'PATCH' }),
};