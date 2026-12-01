# BITE&GO — Spring Boot Food Ordering Platform (Java 21, Redis Cart, JWT, Stripe Wallet)

A production-style food ordering system built with **Java 21, Spring Boot, Redis, and PostgreSQL**.  
Customers browse the daily menu, build carts, pay with an in-app wallet, and track orders.  
Kitchen staff update order status through a controlled flow, while administrators manage menus, items, and accounts.

![App Demo](docs/screenshots/overview.png)

**Video Demo:** [English](https://youtu.be/DtjYFNzHjYg) [Traditional Chinese](https://youtu.be/jGxByzUHz8U)

<!-- Optional: more screenshots -->
<p align="center">
  <img src="docs/screenshots/cart.png" alt="Cart" width="30%" />
  <img src="docs/screenshots/kitchen.png" alt="Kitchen" width="30%" />
  <img src="docs/screenshots/admin.png" alt="Admin" width="30%" />
</p>

## Features

- Phone + password authentication with JWT stored in an HttpOnly cookie
- Daily published menu with ordering time window
- Redis-backed shopping cart (per-account, 2-hour TTL, support for multiple sets)
- Checkout that creates an UNPAID order paid via wallet
- Wallet ledger (balance derived from transactions) + Stripe Hosted Checkout for top-ups
- Kitchen order flow: PENDING → PREPARING → READY (with status logs)
- Admin dashboard: account role/status management, manage menus and items, image upload
- Order history scoped to the current account

## Tech Stack

| Layer       | Technology                          |
|-------------|-------------------------------------|
| Backend     | Java 21, Spring Boot, Spring Security, Spring Data JPA |
| Database    | PostgreSQL                          |
| Cache       | Redis                               |
| Payment     | Stripe SDK (Hosted Checkout)        |
| Frontend    | Static HTML / CSS / JS (BITE&GO design system) |
| Auth        | JWT (HttpOnly cookie)               |

## Architecture

### Component Diagram

![Component Diagram](docs/diagrams/component-diagram-1.png)
![Component Diagram](docs/diagrams/component-diagram-2.png)
![Component Diagram](docs/diagrams/component-diagram-3.png)

The application is a single Spring Boot process exposing REST APIs.  
Key logical components include Authentication, Menu & Cart, Orders & Wallet, Stripe top-up, Kitchen operations, and Administration.  
External systems: PostgreSQL (persistent data), Redis (carts), Stripe (payments), and local filesystem (item images).

### Entity Relationship Diagram

[View ER Diagram (PDF)](docs/diagrams/er-diagram.pdf)

Core entities: accounts & profiles, items & categories, menus & menu items, orders & order items, wallet transactions, and various status/role lookup tables.

## Project Structure

```text
.
├── src/
│   ├── main/
│   │   ├── java/                  # Spring Boot backend source
│   │   └── resources/
│   │       └── application.yml    # Main configuration
│   └── frontend/                  # Static HTML / CSS / JS frontend
├── docs/                          # Place diagrams and screenshots here before committing
│   ├── diagrams/
│   └── screenshots/
└── README.md
```

## Getting Started

### Prerequisites

- Java 21+
- Maven
- PostgreSQL 14+ (running locally)
- Redis 6+ (running locally)
- A tool to serve static files (e.g. VS Code Live Server)
- (Optional) Stripe account for wallet top-up testing

### Setup

1. Start PostgreSQL and Redis manually on your machine.

2. Clone and run the backend:

```bash
git clone <your-repo-url>
cd <repo-name>

# Review src/main/resources/application.yml if needed
mvn spring-boot:run
```

Backend API runs at **http://localhost:8080**.

3. Serve the frontend separately:

- Open the `src/frontend/` folder
- Use Live Server (or any static server) on **http://localhost:5500**

The frontend’s `api.js` sets `API_BASE` to `http://localhost:8080`.  
`app.frontend-url` is `5500`.]

### Important Notes

- `spring.jpa.hibernate.ddl-auto` is **`create-drop`**.  
  Restarting the backend **drops and recreates** all PostgreSQL tables (all data is lost).

- Frontend and backend must both be running (different ports).

- Image uploads are limited to **5 MB** and only accept **JPG, PNG, WEBP**.

## Demo Accounts

Three accounts are pre-registered for testing:

| Role       | Phone      | Password       |
|------------|------------|----------------|
| Customer   | 90000001   | Password123!   |
| Kitchen    | 90000002   | Password123!   |
| Admin      | 90000003   | Password123!   |

> These accounts are created on startup.  

### Environment Variables

The application reads configuration from `src/main/resources/application.yml`.  
Secrets are loaded from environment variables (no defaults for sensitive keys).

| Variable | Required | Description | Example / Default |
|----------|----------|-------------|-------------------|
| `SPRING_DATASOURCE_URL` | No | PostgreSQL JDBC URL | `jdbc:postgresql://localhost:5432/bootcamp_2604` |
| `SPRING_DATASOURCE_USERNAME` | No | Database username | `postgres` |
| `SPRING_DATASOURCE_PASSWORD` | No | Database password | `admin1234` |
| `SPRING_DATA_REDIS_HOST` | No | Redis host | `localhost` |
| `STRIPE_SECRET_KEY` | **Yes** | Stripe secret key (`sk_test_...`) | — |
| `STRIPE_WEBHOOK_SECRET` | **Yes** | Stripe webhook signing secret | — |
| `APP_JWT_SECRET` | **Yes** | JWT signing secret (Base64) | — |
| `APP_FRONTEND_URL` | No | Frontend base URL | `http://localhost:5500` |

#### Example (local)

```bash
export STRIPE_SECRET_KEY=sk_test_your_key_here
export STRIPE_WEBHOOK_SECRET=whsec_your_webhook_secret
export APP_JWT_SECRET=your_jwt_secret_here

mvn spring-boot:run
```

## Key Endpoints

| Method | Path                              | Description                          |
|--------|-----------------------------------|--------------------------------------|
| POST   | /api/auth/register, /login, /logout | Register / Login / Logout          |
| GET    | /api/auth/me                      | Current user                         |
| GET    | /api/menus/today                  | Today's published menu               |
| *      | /api/cart, /api/cart/sets/...     | Cart operations                      |
| POST   | /api/orders/checkout              | Create order from cart               |
| GET    | /api/orders                       | Order history                        |
| GET    | /api/wallet                       | Wallet balance                       |
| POST   | /api/wallet/top-up, /pay/{id}     | Top-up / Pay order                   |
| POST   | /api/wallet/stripe/session        | Create Stripe Checkout session       |
| POST   | /api/wallet/stripe/verify         | Verify Stripe session and credit wallet |
| *      | /api/kitchen/orders/...           | Kitchen status updates               |
| *      | /api/admin/accounts, /items, /menus | Admin operations                   |

## Development Notes

- Cart is stored in Redis with a two-hour TTL and is cleared after successful payment.
- Wallet balance is derived from the transaction ledger (not a mutable balance column).
- Menu ordering window uses `LocalDateTime` to support overnight ranges.
- Image uploads are stored locally and served under `/uploads/**`.
- Configuration is in `src/main/resources/application.yml`.
- Items: list and create only. Menus: create, update time window, update items, and update status (no delete).

## Limitations & Future Work

- Google OAuth is deferred (button visible but disabled).
- Full production Stripe webhook handling can be expanded.
- Image storage is local (consider object storage later).
- Frontend is static HTML + JS, served separately via Live Server (not server-rendered).
- No item update/delete or menu delete endpoints yet.
