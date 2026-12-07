import keycloak from './keycloak.js';

const API_BASE = import.meta.env.VITE_API_URL || 'http://localhost:8880';

async function request(path, options = {}) {
  const headers = { 'Content-Type': 'application/json', ...options.headers };
  if (keycloak.authenticated) {
    await keycloak.updateToken(30).catch(() => keycloak.login());
    headers.Authorization = `Bearer ${keycloak.token}`;
  }

  const res = await fetch(`${API_BASE}${path}`, { ...options, headers });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) {
    throw new Error(data.error || data.message || `Erreur HTTP ${res.status}`);
  }
  return data;
}

export const getBeneficiaries = () => request('/queries/beneficiaries');

export const createBeneficiary = (payload) =>
  request('/commands/beneficiaries', {
    method: 'POST',
    body: JSON.stringify(payload),
  });

export const getTransfers = () => request('/queries/transfers');

export const createTransfer = (payload) =>
  request('/commands/transfers', {
    method: 'POST',
    body: JSON.stringify(payload),
  });

export const updateTransferStatus = (id, status) =>
  request(`/commands/transfers/${id}/status`, {
    method: 'PUT',
    body: JSON.stringify({ status }),
  });

export const askChatbot = (question) =>
  request('/chat', {
    method: 'POST',
    body: JSON.stringify({ question }),
  });
