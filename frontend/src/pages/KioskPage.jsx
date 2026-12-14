import { useEffect, useState } from 'react';
import { useNavigate } from 'react-router-dom';
import { api } from '../api/kioskApi';

export default function KioskPage() {
  const [categories, setCategories] = useState([]);
  const [activeCat, setActiveCat] = useState(null);
  const [items, setItems] = useState([]);
  const [cart, setCart] = useState([]);
  const navigate = useNavigate();

  useEffect(() => {
    api.getCategories().then((cats) => {
      setCategories(cats);
      if (cats.length) setActiveCat(cats[0].id);
    }).catch(console.error);
  }, []);

  useEffect(() => {
    if (activeCat) {
      api.getItems(activeCat).then(setItems).catch(console.error);
    }
  }, [activeCat]);

  const addToCart = (item) => {
    setCart((prev) => {
      const existing = prev.find((c) => c.menuItemId === item.id);
      if (existing) {
        return prev.map((c) =>
          c.menuItemId === item.id ? { ...c, quantity: c.quantity + 1 } : c
        );
      }
      return [...prev, {
        menuItemId: item.id,
        name: item.name,
        price: item.price,
        quantity: 1,
        specialInstructions: '',
      }];
    });
  };

  const removeItem = (menuItemId) => {
    setCart((prev) => prev.filter((c) => c.menuItemId !== menuItemId));
  };

  const total = cart.reduce((sum, c) => sum + c.price * c.quantity, 0);

  const checkout = async () => {
    try {
      const order = await api.createOrder(
        cart.map(({ menuItemId, quantity, specialInstructions }) =>
          ({ menuItemId, quantity, specialInstructions })
        )
      );
      navigate('/payment', { state: { order } });
    } catch (e) {
      alert('Failed: ' + e.message);
    }
  };

  return (
    <>
      <header className="bk-header">
        <h1>🍔 Burger King Kiosk</h1>
        <button className="nav-btn" onClick={() => navigate('/kitchen')}>
          Kitchen View
        </button>
      </header>

      <div className="kiosk-layout">
        {/* Categories */}
        <aside className="categories">
          {categories.map((c) => (
            <button
              key={c.id}
              className={`cat-btn ${activeCat === c.id ? 'active' : ''}`}
              onClick={() => setActiveCat(c.id)}
            >
              {c.name}
            </button>
          ))}
        </aside>

        {/* Menu */}
        <main className="menu-grid">
          {items.map((item) => (
            <div key={item.id} className="menu-card">
              <h3>{item.name}</h3>
              <div className="desc">{item.description}</div>
              <div className="price">${item.price.toFixed(2)}</div>
              <button className="add-btn" onClick={() => addToCart(item)}>
                Add +
              </button>
            </div>
          ))}
        </main>

        {/* Cart */}
        <aside className="cart">
          <h2>Your Order</h2>
          <div className="cart-items">
            {cart.length === 0 && <p style={{ color: '#999' }}>Cart is empty</p>}
            {cart.map((c) => (
              <div key={c.menuItemId} className="cart-item">
                <div className="line">
                  <span>{c.name}</span>
                  <span>${(c.price * c.quantity).toFixed(2)}</span>
                </div>
                <div className="qty">Qty: {c.quantity}</div>
                <button className="remove" onClick={() => removeItem(c.menuItemId)}>
                  Remove
                </button>
              </div>
            ))}
          </div>
          <div className="cart-total">
            <span>Total</span>
            <span>${total.toFixed(2)}</span>
          </div>
          <button className="pay-btn" disabled={cart.length === 0} onClick={checkout}>
            Checkout →
          </button>
        </aside>
      </div>
    </>
  );
}