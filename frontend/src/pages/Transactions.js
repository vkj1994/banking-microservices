import React, { useState, useEffect } from 'react';
import { Link, useSearchParams } from 'react-router-dom';
import { useAuth } from '../App';
import { getAccounts, getTransactions } from '../api';
import './Transactions.css';

export default function Transactions() {
  const { user } = useAuth();
  const [searchParams] = useSearchParams();
  const accountIdParam = searchParams.get('accountId');
  const [accounts, setAccounts] = useState([]);
  const [selectedAccountId, setSelectedAccountId] = useState(accountIdParam || '');
  const [transactions, setTransactions] = useState([]);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');

  useEffect(() => {
    getAccounts(user.userId).then(setAccounts).catch(() => setAccounts([]));
  }, [user.userId]);

  useEffect(() => {
    if (accountIdParam) setSelectedAccountId(accountIdParam);
  }, [accountIdParam]);

  useEffect(() => {
    if (!selectedAccountId) {
      setTransactions([]);
      setLoading(false);
      return;
    }
    setLoading(true);
    setError('');
    getTransactions(selectedAccountId)
      .then(setTransactions)
      .catch((err) => {
        setError(err.message || 'Failed to load transactions');
        setTransactions([]);
      })
      .finally(() => setLoading(false));
  }, [selectedAccountId]);

  const currentAccount = accounts.find((a) => String(a.id) === String(selectedAccountId));

  return (
    <div className="transactions-page">
      <header className="page-header">
        <Link to="/dashboard">← Dashboard</Link>
        <h1>Transaction History</h1>
      </header>
      <div className="transactions-content">
        <div className="account-selector">
          <label>Select account</label>
          <select
            value={selectedAccountId}
            onChange={(e) => setSelectedAccountId(e.target.value)}
          >
            <option value="">-- Select account --</option>
            {accounts.map((acc) => (
              <option key={acc.id} value={acc.id}>
                {acc.accountNumber} {currentAccount && acc.id === currentAccount.id ? `(₹${parseFloat(acc.balance).toLocaleString('en-IN', { minimumFractionDigits: 2 })})` : ''}
              </option>
            ))}
          </select>
        </div>
        {error && <div className="error">{error}</div>}
        {!selectedAccountId ? (
          <p>Select an account to view transactions.</p>
        ) : loading ? (
          <p>Loading...</p>
        ) : (
          <div className="table-wrap">
            <table className="transactions-table">
              <thead>
                <tr>
                  <th>Date</th>
                  <th>Type</th>
                  <th>From / To</th>
                  <th>Amount</th>
                </tr>
              </thead>
              <tbody>
                {transactions.length === 0 ? (
                  <tr>
                    <td colSpan={4}>No transactions found.</td>
                  </tr>
                ) : (
                  transactions.map((tx) => {
                    const isOut = String(tx.fromAccountId) === String(selectedAccountId);
                    const otherId = isOut ? tx.toAccountId : tx.fromAccountId;
                    return (
                      <tr key={tx.id}>
                        <td>{tx.createdAt ? new Date(tx.createdAt).toLocaleString() : '-'}</td>
                        <td>{tx.transactionType || 'TRANSFER'}</td>
                        <td>{isOut ? `To #${otherId}` : `From #${otherId}`}</td>
                        <td className={isOut ? 'debit' : 'credit'}>
                          {isOut ? '-' : '+'}₹{parseFloat(tx.amount).toLocaleString('en-IN', { minimumFractionDigits: 2 })}
                        </td>
                      </tr>
                    );
                  })
                )}
              </tbody>
            </table>
          </div>
        )}
      </div>
    </div>
  );
}
