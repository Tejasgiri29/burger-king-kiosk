# 🍔 Burger King Kiosk System

![CI](https://github.com/Tejasgiri29/burger-king-kiosk/actions/workflows/ci.yml/badge.svg)
![Java](https://img.shields.io/badge/Java-21-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.2-brightgreen)
![React](https://img.shields.io/badge/React-19-blue)
![Docker](https://img.shields.io/badge/Docker-compose-2496ED)

A full-stack **self-order kiosk** for a Burger King style restaurant. Customers browse the menu, customize their order, pay, and receive a live-updating order number. Kitchen staff see paid orders in real time on a live board and progress them through the pipeline.

---

## ✨ Features

### Customer Kiosk
- 🍟 Browse menu by category (Burgers, Sides, Drinks, Combos)
- 🛒 Add items to cart with quantity + special instructions
- 💳 Checkout → mock payment gateway (95% success rate)
- 🎫 Confirmation screen with order number + **live status updates**

### Kitchen Staff Board
- 🔐 JWT-protected login (`admin` / `admin123`)
- 👨‍🍳 Live order queue — **updates instantly** via WebSocket (STOMP)
- 📋 "Mark Ready" / "Complete" actions
- 🔄 Auto-reconnect on network drop

### Backend
- REST API + Swagger UI
- Order lifecycle: `PENDING_PAYMENT → PAID → READY → COMPLETED`
- Mock payment gateway
- JPA/Hibernate entities → PostgreSQL
- Spring Security (JWT, stateless)
- WebSocket push notifications (STOMP)

### Infrastructure
- 🐳 Dockerized — one command runs everything
- ✅ JUnit 5 + Mockito unit + slice tests
- 🔄 GitHub Actions CI (backend tests + frontend build)

---

## 🖼 Screenshots

| Kiosk | Payment |
|-------|---------|
| ![Kiosk](docs/screenshots/kiosk.png) | ![Payment](docs/screenshots/payment.png) |

| Confirmation | Kitchen Board |
|--------------|---------------|
| ![Confirmation](docs/screenshots/confirmation.png) | ![Kitchen](docs/screenshots/kitchen.png) |

> Run `docker-compose up` and open `http://localhost:5173` to see it live.

---

## 🏗 Architecture

```text
┌─────────────────────────────────────────────────────────────────┐
│                            Browser                              │
│   ┌──────────────────┐          ┌──────────────────────┐        │
│   │     Kiosk UI     │          │    Kitchen Board     │        │
│   │     (React)      │          │  (React + WebSocket) │        │
│   └────────┬─────────┘          └──────────┬───────────┘        │
└────────────┼───────────────────────────────┼────────────────────┘
             │ REST + JWT                    │ REST + JWT
             │                               │ STOMP / WS
             ▼                               ▼
┌─────────────────────────────────────────────────────────────────┐
│   Nginx (serves React build, reverse-proxies /api and /ws)      │
└───────────────────────────────┬─────────────────────────────────┘
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                    Spring Boot 4 (port 8080)                    │
│     Controllers → Services → Repositories → JPA                 │
│     • REST API (menu, orders, payments, kitchen)                │
│     • Spring Security + JWT                                     │
│     • WebSocket broker (/topic/orders)                          │
│     • Swagger UI                                                │
└───────────────────────────────┬─────────────────────────────────┘
                                ▼
┌─────────────────────────────────────────────────────────────────┐
│                   PostgreSQL 16 (port 5433)                     │
└─────────────────────────────────────────────────────────────────┘
```

---

## 🚀 Quick Start (Docker — recommended)

```bash
git clone https://github.com/Tejasgiri29/burger-king-kiosk.git
cd burger-king-kiosk
docker-compose up -d --build
```

First build takes 3–5 minutes (downloads base images + compiles). Then:

| URL | What |
|-----|------|
| `http://localhost:5173/` | Customer kiosk |
| `http://localhost:5173/kitchen` | Staff board (login required) |
| `http://localhost:8080/api/health` | Backend health check |
| `http://localhost:8080/swagger-ui/index.html` | Swagger / OpenAPI docs |

### Try the full flow:
1. Open the kiosk → add Whopper + Fries → Checkout → Pay with `CARD`
2. Open `/kitchen` in another tab → login `admin` / `admin123`
3. Watch the order appear instantly on the kitchen board
4. Click **Mark Ready** → the customer's confirmation page updates automatically

---

## 🛠 Run Locally (Dev Mode)

### Prerequisites
- Java 21
- Node.js 20+
- Docker Desktop
- PostgreSQL can run via Docker (below)

### 1. Start the database
```bash
docker-compose up -d postgres
```

### 2. Start the backend
```bash
cd backend
./mvnw spring-boot:run
```
Backend: `http://localhost:8080`

### 3. Start the frontend
```bash
cd frontend
npm install
npm run dev
```
Frontend: `http://localhost:5173`

---

## 🧪 Tests

```bash
cd backend
./mvnw test
```

| Test class | Type | Tests |
|------------|------|-------|
| `OrderServiceTest` | Unit (Mockito) | Order creation, validation, pricing |
| `PaymentServiceTest` | Unit | Payment flow, error handling |
| `MenuControllerTest` | Web slice (MockMvc) | HTTP responses |

Total: **10 tests, 0 failures.**  
CI runs these on every push via `.github/workflows/ci.yml`.

---

## 🔑 Default Credentials

| Role | Username | Password |
|------|----------|----------|
| Kitchen staff | `admin` | `admin123` |

> ⚠️ Change these in `backend/src/main/resources/application.yml` (`app.admin.*`) before any real deployment.

---

## 📁 Project Structure

```text
burger-king-kiosk/
├── backend/                          # Spring Boot 4
│   ├── pom.xml
│   └── src/main/java/com/bk/kiosk/
│       ├── config/                   # DataSeeder, WebSocketConfig
│       ├── controller/               # REST endpoints
│       ├── dto/                      # Request/Response records
│       ├── entity/                   # JPA entities
│       ├── exception/                # Custom exceptions + GlobalExceptionHandler
│       ├── repository/               # Spring Data JPA interfaces
│       ├── security/                 # JwtService, JwtAuthFilter, SecurityConfig
│       └── service/                  # Business logic + event publisher
├── frontend/                         # React + Vite
│   ├── src/
│   │   ├── api/                      # kioskApi.js (REST client)
│   │   ├── pages/                    # Kiosk, Payment, Confirmation, Kitchen, Login
│   │   ├── App.jsx
│   │   └── index.css
│   ├── Dockerfile
│   └── nginx.conf
├── docs/
│   └── screenshots/
├── .github/
│   └── workflows/ci.yml
├── docker-compose.yml
└── README.md
```

---

## 🔌 API Reference

### Menu (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/menu/categories` | List categories |
| `GET` | `/api/menu/categories/{id}/items` | Items in a category |

### Orders (public)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/orders` | Create order |
| `GET` | `/api/orders/{orderNumber}` | Get order + status |
| `POST` | `/api/orders/{orderNumber}/pay` | Pay (mock gateway) |

### Kitchen (JWT-protected)
| Method | Endpoint | Description |
|--------|----------|-------------|
| `GET` | `/api/kitchen/orders?status=PAID` | Queue by status |
| `PATCH` | `/api/kitchen/orders/{id}/status?status=READY` | Update status |

### Auth
| Method | Endpoint | Description |
|--------|----------|-------------|
| `POST` | `/api/auth/login` | Get JWT token |

### WebSocket
- **Endpoint:** `ws://localhost:8080/ws`
- **Topic:** `/topic/orders` — receives every order creation / status change

Full interactive API docs: `http://localhost:8080/swagger-ui/index.html`

---

## 💡 Skills Demonstrated
- Java 21 · Spring Boot 4 · Spring Data JPA · Hibernate
- Spring Security · JWT · STOMP over WebSocket
- PostgreSQL · Docker · docker-compose
- React 19 · React Router · Vite
- JUnit 5 · Mockito · MockMvc
- GitHub Actions CI

---

## 🗺 Roadmap
- [ ] Real payment gateway (Stripe test mode)
- [ ] Order history / receipts
- [ ] Multi-store / multi-kiosk support
- [ ] Admin menu management UI
- [ ] Push notifications via Service Worker
- [ ] Deploy to cloud (Vercel + Render)

---

## 📄 License
MIT — free to use and learn from.