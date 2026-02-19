import React, { useState, useEffect } from 'react';
import { Link } from 'react-router-dom';
import { useAuth } from '../App';
import { getAccounts, transfer } from '../api';
import './Transfer.css';

export default function Transfer() {
  const { user } = useAuth();
  const [accounts, setAccounts] = useState([]);
  const [fromAccountId, setFromAccountId] = useState('');
  const [toAccountNumber, setToAccountNumber] = useState('');
  const [amount, setAmount] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  useEffect(() => {
    getAccounts(user.userId).then(setAccounts).catch(() => setAccounts([]));
  }, [user.userId]);

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');
    if (!fromAccountId || !toAccountNumber.trim() || !amount || parseFloat(amount) <= 0) {
      setError('Please fill all fields with valid amount.');
      return;
    }
    setLoading(true);
    try {
      await transfer(parseInt(fromAccountId, 10), toAccountNumber.trim(), amount);
      setSuccess('Transfer successful!');
      setAmount('');
      setToAccountNumber('');
    } catch (err) {
      setError(err.message || 'Transfer failed');
    } finally {
      setLoading(false);
    }
  };

  return (
    <div className="transfer-page">
      <header className="page-header">
        <Link to="/dashboard">← Dashboard</Link>
        <h1>Transfer Money</h1>
      </header>
      <div className="transfer-card">
        {error && <div className="error">{error}</div>}
        {success && <div className="success">{success}</div>}
        <form onSubmit={handleSubmit}>
          <label>From account</label>
          <select
            value={fromAccountId}
            onChange={(e) => setFromAccountId(e.target.value)}
            required
          >
            <option value="">Select account</option>
            {accounts.map((acc) => (
              <option key={acc.id} value={acc.id}>
                {acc.accountNumber} (₹{parseFloat(acc.balance).toLocaleString('en-IN', { minimumFractionDigits: 2 })})
              </option>
            ))}
          </select>
          <label>To account number (10 digits)</label>
          <input
            type="text"
            placeholder="Enter account number"
            value={toAccountNumber}
            onChange={(e) => setToAccountNumber(e.target.value.replace(/\D/g, '').slice(0, 10))}
            maxLength={10}
            required
          />
          <label>Amount (₹)</label>
          <input
            type="number"
            placeholder="0.00"
            min="0.01"
            step="0.01"
            value={amount}
            onChange={(e) => setAmount(e.target.value)}
            required
          />
          <button type="submit" disabled={loading}>
            {loading ? 'Processing...' : 'Transfer'}
          </button>
        </form>
      </div>
    </div>
  );
}
