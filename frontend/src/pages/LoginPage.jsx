import { useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { setAuthToken } from '../api/kioskApi';

export default function LoginPage() {
  const [username, setUsername] = useState('admin');
  const [password, setPassword] = useState('admin123');
  const [error, setError] = useState('');
  const navigate = useNavigate();

  const login = async () => {
    try {
      const res = await fetch('/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ username, password }),
      });
      if (!res.ok) throw new Error('Invalid credentials');
      const data = await res.json();
      setAuthToken(data.token);
      navigate('/kitchen');
    } catch (e) {
      setError(e.message);
    }
  };

  return (
    <>
      <header className="bk-header"><h1>🍔 Staff Login</h1></header>
      <div className="payment-wrap">
        <h2>Kitchen Login</h2>
        <input
          value={username}
          onChange={(e) => setUsername(e.target.value)}
          placeholder="Username"
          style={{ width: '100%', padding: 12, marginBottom: 8, borderRadius: 8, border: '1px solid #ccc' }}
        />
        <input
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          placeholder="Password"
          style={{ width: '100%', padding: 12, marginBottom: 8, borderRadius: 8, border: '1px solid #ccc' }}
        />
        {error && <div className="error">{error}</div>}
        <button className="pay-go" onClick={login}>Login</button>
      </div>
    </>
  );
}