# Banking Microservices

A simplified digital banking application built with **Java Spring Boot** and **React** using a microservices architecture.

## Architecture

| Service            | Port | Description                          |
|--------------------|------|--------------------------------------|
| Eureka Server      | 8761 | Service discovery                    |
| API Gateway        | 8080 | Single entry point (Spring Cloud Gateway) |
| User Service       | 8081 | Registration, Login (JWT)           |
| Account Service    | 8082 | Create account, View balance, List accounts |
| Transaction Service| 8083 | Fund transfer, Transaction history  |
| Frontend (React)   | 3000 | Login, Dashboard, Transfer, Transactions |

## Prerequisites

- **Java 17**
- **Maven 3.8+**
- **Node.js 18+** and npm (for frontend)

## How to Run

**Start services in this order** (each in a separate terminal):

### 1. Eureka Server (Port 8761)
```bash
cd eureka-server
mvn spring-boot:run
```
Wait until Eureka dashboard is up: http://localhost:8761

### 2. API Gateway (Port 8080)
```bash
cd api-gateway
mvn spring-boot:run
```

### 3. User Service (Port 8081)
```bash
cd user-service
mvn spring-boot:run
```

### 4. Account Service (Port 8082)
```bash
cd account-service
mvn spring-boot:run
```

### 5. Transaction Service (Port 8083)
```bash
cd transaction-service
mvn spring-boot:run
```

### 6. Frontend (Port 3000)
```bash
cd frontend
npm install
npm start
```

Then open **http://localhost:3000** in your browser.

---

## Run and verify locally

1. **Start backend** (5 terminals): run each service in order as above. Wait for Eureka at http://localhost:8761 and ensure all services register.
2. **Start frontend**: `cd frontend && npm install && npm start`. Browser should open at http://localhost:3000 (or open it manually).
3. **Verify**:
   - **Login**: Use `user1@bank.com` / `password123` → you should land on the Dashboard.
   - **Dashboard**: You should see total balance and accounts (e.g. 1000000001, 1000000002). Try "Create New Account" and "Transfer Money".
   - **Transfer**: Choose "From account", enter a valid "To account number" (e.g. `1000000003`), amount → Submit. You should see "Transfer successful!".
   - **Transactions**: Open "View transactions" on an account or go to Transactions and select an account → table shows last 20 transactions.
4. **Optional**: Register a new user from the Login page, then log in and create an account.

---

## Sample Credentials (Test Data)

Two users are pre-created on startup:

| Email           | Password   |
|----------------|------------|
| user1@bank.com | password123 |
| user2@bank.com | password123 |

**Pre-created accounts (3):**
- User 1: accounts `1000000001` (₹5000), `1000000002` (₹3000)
- User 2: account `1000000003` (₹2500)

**Sample transactions:** 5 sample transactions are loaded for display.

---

## API Endpoints

All API calls go through the **API Gateway** at `http://localhost:8080`.

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | /api/users/register | Register (email, password, fullName, phone) |
| POST | /api/users/login | Login → returns JWT (24hr expiry) |
| POST | /api/accounts | Create account (body: `{ "userId": 1 }`) |
| GET | /api/accounts/user/{userId} | List accounts for user |
| GET | /api/accounts/{id} | Get account by ID |
| POST | /api/transactions/transfer | Transfer (body: fromAccountId, toAccountNumber, amount) |
| GET | /api/transactions/account/{accountId} | Last 20 transactions |

**Note:** Login and Register do not require Authorization header. Other endpoints expect `Authorization: Bearer <JWT>` (frontend sends this automatically after login).

---

## Known Limitations

1. **JWT validation:** API Gateway does not validate JWT; User Service issues the token. For production, add a gateway filter to validate JWT.
2. **H2 in-memory:** All services use H2 in-memory DB. Data is lost on restart. For persistence, switch to MySQL and run schema scripts.
3. **CORS:** Frontend proxy (port 3000 → 8080) is used in development. For production, configure CORS on the gateway.
4. **Service order:** Eureka and Gateway must start before other services; Account Service should start before Transaction Service (for load-balancer resolution).

---

## Optional: Docker Compose

```bash
docker-compose up -d
```

See `docker-compose.yml` for service definitions. Frontend must be run locally with `npm start` and `REACT_APP_API_URL=http://localhost:8080` if backend runs in Docker.

---

## Project Structure

```
banking-microservices/
├── eureka-server/
├── api-gateway/
├── user-service/
├── account-service/
├── transaction-service/
├── frontend/
├── README.md
└── docker-compose.yml
```

---

## Tech Stack

- **Backend:** Spring Boot 3.2, Spring Cloud (Eureka, Gateway), Spring Data JPA, H2, JWT (jjwt), Lombok
- **Frontend:** React 18, React Router 6, fetch API
- **Database:** H2 in-memory (per service)

---

## Pushing to GitHub

From the project root:

```bash
git init
git add .
git commit -m "Initial commit: Banking microservices with React frontend"
```

Create a new repository on GitHub (e.g. `banking-microservices`), then:

```bash
git remote add origin https://github.com/YOUR_USERNAME/banking-microservices.git
git branch -M main
git push -u origin main
```

Replace `YOUR_USERNAME` with your GitHub username. If you use SSH: `git@github.com:YOUR_USERNAME/banking-microservices.git`.
