import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../App';
import { getAccounts, createAccount } from '../api';
import './Dashboard.css';

export default function Dashboard() {
  const { user, logout } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const [creating, setCreating] = useState(false);

  const loadAccounts = async () => {
    try {
      const data = await getAccounts(user.userId);
      setAccounts(data);
    } catch (err) {
      setError(err.message || 'Failed to load accounts');
    } finally {
      setLoading(false);
    }
  };

  useEffect(() => {
    loadAccounts();
  }, [user.userId]);

  const handleCreateAccount = async () => {
    setCreating(true);
    setError('');
    try {
      await createAccount(user.userId);
      await loadAccounts();
    } catch (err) {
      setError(err.message || 'Failed to create account');
    } finally {
      setCreating(false);
    }
  };

  const totalBalance = accounts.reduce((sum, a) => sum + parseFloat(a.balance || 0), 0);

  return (
    <div className="dashboard">
      <header className="dashboard-header">
        <h1>Dashboard</h1>
        <div>
          <span className="user-name">{user.fullName || user.email}</span>
          <button onClick={logout} className="btn-logout">Logout</button>
        </div>
      </header>
      {error && <div className="error-banner">{error}</div>}
      <div className="dashboard-content">
        <div className="summary-card">
          <h2>Total Balance</h2>
          <p className="balance">₹{totalBalance.toLocaleString('en-IN', { minimumFractionDigits: 2 })}</p>
        </div>
        <div className="actions">
          <Link to="/transfer" className="btn btn-primary">Transfer Money</Link>
          <button onClick={handleCreateAccount} disabled={creating} className="btn btn-secondary">
            {creating ? 'Creating...' : 'Create New Account'}
          </button>
        </div>
        <section className="accounts-section">
          <h2>My Accounts</h2>
          {loading ? (
            <p>Loading accounts...</p>
          ) : accounts.length === 0 ? (
            <p>No accounts yet. Create one above.</p>
          ) : (
            <div className="accounts-grid">
              {accounts.map((acc) => (
                <div key={acc.id} className="account-card">
                  <div className="account-number">{acc.accountNumber}</div>
                  <div className="account-balance">₹{parseFloat(acc.balance).toLocaleString('en-IN', { minimumFractionDigits: 2 })}</div>
                  <div className="account-type">{acc.accountType || 'SAVINGS'}</div>
                  <Link to={`/transactions?accountId=${acc.id}`} className="link-small">View transactions</Link>
                </div>
              ))}
            </div>
          )}
        </section>
      </div>
    </div>
  );
}
