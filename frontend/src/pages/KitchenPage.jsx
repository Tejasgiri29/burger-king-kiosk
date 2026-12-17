import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api, setAuthToken } from '../api/kioskApi';

export default function KitchenPage() {
  const [paid, setPaid] = useState([]);
  const [ready, setReady] = useState([]);
  const navigate = useNavigate();

  const load = async () => {
    try {
      const [p, r] = await Promise.all([
        api.kitchenQueue('PAID'),
        api.kitchenQueue('READY'),
      ]);
      setPaid(p);
      setReady(r);
    } catch (e) {
      if (e.message === 'Unauthorized') navigate('/login');
    }
  };

  useEffect(() => {
    load();
    const t = setInterval(load, 5000);
    return () => clearInterval(t);
  }, []);

  const markReady = async (id) => {
    await api.updateStatus(id, 'READY');
    load();
  };

  const markCompleted = async (id) => {
    await api.updateStatus(id, 'COMPLETED');
    load();
  };

  return (
    <>
      <header className="bk-header">
        <h1>👨‍🍳 Kitchen Board</h1>
        <div style={{ display: 'flex', gap: 8 }}>
        <button className="nav-btn" onClick={() => navigate('/')}>
          Back to Kiosk
        </button>
        <button
          className="nav-btn"
            onClick={() => {
              setAuthToken(null);
              navigate('/login');
          }}
        >
          Logout
        </button>
        </div>
      </header>
      <div className="kitchen-wrap">
        <div className="kitchen-cols">
          <div className="kitchen-col">
            <h3>🟠 New Orders ({paid.length})</h3>
            {paid.map((o) => (
              <div key={o.id} className="order-card">
                <div className="no">{o.orderNumber}</div>
                <ul>
                  {o.items.map((i) => (
                    <li key={i.id}>
                      {i.quantity} × {i.menuItemName}
                      {i.specialInstructions && ` — ${i.specialInstructions}`}
                    </li>
                  ))}
                </ul>
                <button onClick={() => markReady(o.id)}>Mark Ready</button>
              </div>
            ))}
          </div>
          <div className="kitchen-col">
            <h3>🔵 Ready for pickup ({ready.length})</h3>
            {ready.map((o) => (
              <div key={o.id} className="order-card">
                <div className="no">{o.orderNumber}</div>
                <ul>
                  {o.items.map((i) => (
                    <li key={i.id}>{i.quantity} × {i.menuItemName}</li>
                  ))}
                </ul>
                <button onClick={() => markCompleted(o.id)}>Complete</button>
              </div>
            ))}
          </div>
        </div>
      </div>
    </>
  );
}