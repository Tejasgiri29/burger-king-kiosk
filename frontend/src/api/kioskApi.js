const BASE = '/api';

async function request(path, options = {}) {
  const res = await fetch(BASE + path, {
    headers: { 'Content-Type': 'application/json' },
    ...options,
  });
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