import { useState } from 'react';
import { useLocation, useNavigate } from 'react-router-dom';
import { api } from '../api/kioskApi';

export default function PaymentPage() {
  const { state } = useLocation();
  const navigate = useNavigate();
  const order = state?.order;

  const [method, setMethod] = useState('CARD');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  if (!order) {
    return (
      <div className="payment-wrap">
        <h2>No order found</h2>
        <button className="pay-go" onClick={() => navigate('/')}>Back to Kiosk</button>
      </div>
    );
  }

  const doPay = async () => {
    setLoading(true);
    setError('');
    try {
      const payment = await api.pay(order.orderNumber, method);
      if (payment.status === 'SUCCESS') {
        navigate('/confirmation', {
          state: { order, payment },
        });
      } else {
        setError('Payment failed. Please try again.');
      }
    } catch (e) {
      setError(e.message);
    } finally {
      setLoading(false);
    }
  };

  return (
    <>
      <header className="bk-header">
        <h1>🍔 Burger King Kiosk — Payment</h1>
      </header>
      <div className="payment-wrap">
        <h2>Order {order.orderNumber}</h2>
        <ul style={{ marginBottom: 16 }}>
          {order.items.map((i) => (
            <li key={i.id} style={{ display: 'flex', justifyContent: 'space-between', padding: '4px 0' }}>
              <span>{i.quantity} × {i.menuItemName}</span>
              <span>${i.lineTotal.toFixed(2)}</span>
            </li>
          ))}
        </ul>
        <div className="cart-total">
          <span>Total</span>
          <span>${order.totalAmount.toFixed(2)}</span>
        </div>

        <h3 style={{ marginBottom: 8 }}>Select Payment Method</h3>
        <div className="method-grid">
          {['CARD', 'CASH', 'MOBILE'].map((m) => (
            <button
              key={m}
              className={`method-btn ${method === m ? 'selected' : ''}`}
              onClick={() => setMethod(m)}
            >
              {m}
            </button>
          ))}
        </div>

        {error && <div className="error">{error}</div>}

        <button className="pay-go" disabled={loading} onClick={doPay}>
          {loading ? 'Processing...' : `Pay $${order.totalAmount.toFixed(2)}`}
        </button>
      </div>
    </>
  );
}