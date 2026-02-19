const API_BASE = process.env.REACT_APP_API_URL || '';

function getHeaders(includeAuth = true) {
  const headers = { 'Content-Type': 'application/json' };
  if (includeAuth) {
    const token = localStorage.getItem('token');
    if (token) headers['Authorization'] = `Bearer ${token}`;
  }
  return headers;
}

export async function register(email, password, fullName, phone) {
  const res = await fetch(`${API_BASE}/api/users/register`, {
    method: 'POST',
    headers: getHeaders(false),
    body: JSON.stringify({ email, password, fullName, phone }),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Registration failed');
  }
  return res.json();
}

export async function login(email, password) {
  const res = await fetch(`${API_BASE}/api/users/login`, {
    method: 'POST',
    headers: getHeaders(false),
    body: JSON.stringify({ email, password }),
  });
  if (!res.ok) {
    const err = await res.json().catch(() => ({}));
    throw new Error(err.message || 'Login failed');
  }
  return res.json();
}

export async function getAccounts(userId) {
  const res = await fetch(`${API_BASE}/api/accounts/user/${userId}`, {
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch accounts');
  return res.json();
}

export async function createAccount(userId) {
  const res = await fetch(`${API_BASE}/api/accounts`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify({ userId }),
  });
  if (!res.ok) throw new Error('Failed to create account');
  return res.json();
}

export async function transfer(fromAccountId, toAccountNumber, amount) {
  const res = await fetch(`${API_BASE}/api/transactions/transfer`, {
    method: 'POST',
    headers: getHeaders(),
    body: JSON.stringify({
      fromAccountId,
      toAccountNumber,
      amount: parseFloat(amount),
    }),
  });
  const data = await res.json().catch(() => ({}));
  if (!res.ok) throw new Error(data.message || 'Transfer failed');
  return data;
}

export async function getTransactions(accountId) {
  const res = await fetch(`${API_BASE}/api/transactions/account/${accountId}`, {
    headers: getHeaders(),
  });
  if (!res.ok) throw new Error('Failed to fetch transactions');
  return res.json();
}
