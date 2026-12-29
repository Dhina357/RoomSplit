const API_BASE = import.meta.env.VITE_API_BASE_URL || "http://localhost:8080/api";

async function request(path, options = {}) {
  const response = await fetch(`${API_BASE}${path}`, {
    ...options,
    headers: {
      "Content-Type": "application/json",
      ...(options.headers || {})
    }
  });

  const data = await response.json().catch(() => ({}));
  if (!response.ok) {
    throw new Error(data.error || data.message || "Request failed");
  }
  return data;
}

export const createGroup = (payload) =>
  request("/groups", { method: "POST", body: JSON.stringify(payload) });

export const joinGroup = (payload) =>
  request("/groups/join", { method: "POST", body: JSON.stringify(payload) });

export const getExpenses = (groupId) =>
  request(`/groups/${groupId}/expenses`);

export const getBalances = (groupId) =>
  request(`/groups/${groupId}/balances`);

export const addExpense = (groupId, payload) =>
  request(`/groups/${groupId}/expenses`, {
    method: "POST",
    body: JSON.stringify(payload)
  });