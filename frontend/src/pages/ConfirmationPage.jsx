import { useEffect, useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api/kioskApi';

export default function ConfirmationPage() {
  const { state } = useLocation();
  const navigate = useNavigate();
  const { order } = state || {};
  const [status, setStatus] = useState(order?.status || 'PAID');

  useEffect(() => {
    if (!order?.orderNumber) return;
    const interval = setInterval(async () => {
      try {
        const fresh = await api.getOrder(order.orderNumber);
        setStatus(fresh.status);
      } catch {}
    }, 3000);
    return () => clearInterval(interval);
  }, [order?.orderNumber]);

  if (!order) {
    return (
      <div className="confirm-wrap">
        <h2>No order</h2>
        <button className="pay-go" onClick={() => navigate('/')}>Back to Kiosk</button>
      </div>
    );
  }

  const label = {
    PAID: 'Paid — Preparing your order',
    PREPARING: 'Your order is being prepared 👨‍🍳',
    READY: 'Your order is ready! 🎉',
    COMPLETED: 'Completed — Enjoy!',
  }[status] || status;

  return (
    <>
      <header className="bk-header">
        <h1>🍔 Burger King Kiosk</h1>
      </header>
      <div className="confirm-wrap">
        <h2>Thank you for your order!</h2>
        <div className="order-no">{order.orderNumber}</div>
        <p>Please keep this number and wait for your order.</p>
        <div className={`status-badge ${status.toLowerCase()}`}>{label}</div>
        <div style={{ marginTop: 24 }}>
          <button className="pay-go" onClick={() => navigate('/')}>
            Start a New Order
          </button>
        </div>
      </div>
    </>
  );
}