# FlightBooking – Spring Boot (Java) + JWT + H2/MySQL + Stripe (optional)
![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-brightgreen)
![Maven](https://img.shields.io/badge/Maven-3.9-blue)
![Database](https://img.shields.io/badge/DB-H2%20%7C%20MySQL-lightgrey)
![License](https://img.shields.io/badge/License-MIT-yellow)


Demo flight booking system showcasing concurrent programming and modern web architecture:

---
## Tech Stack

- **Backend**: Java + Spring Boot, JPA/Hibernate, Spring Security (JWT)
- **DB**: H2 in-memory (default) or MySQL
- **Payments**: Stripe Checkout (feature flag: `app.payments.enabled`)
- **Architecture**: MVC + DTO + Service/Repository, concurrency control with `@Version` on `Seat` entity and temporary reservations with automatic release (cron)

---

## Features
- User registration & login with **JWT authentication**
- **Flight search** with filters (city, date, seats)
- **Pending reservations** with seat locking & auto-expiry
- **Final reservation confirmation**
- **Stripe Checkout** integration (optional, feature flag)
- **Concurrency control** with `@Version` on seats
- **Seed data** for quick demo flights
- Profiles: **H2** (quick demo) & **MySQL (dev)**
- **H2 console** available at `/h2`

## Table of Contents
- [Prerequisites](#-prerequisites)
- [Profiles & Config](#-profiles--config)
- [Quick Run (H2)](#-quick-run-h2)
- [Run with MySQL (dev profile)](#-run-with-mysql-dev-profile)
- [Authentication & JWT](#-authentication--jwt)
- [Functional Flow](#-functional-flow-search--pending-reservation--payment)
- [API Examples (curl)](#-api-examples-curl)
- [Seed Data](#-seed-data)
- [H2 Console](#-h2-console)
- [CORS & Frontend](#-cors--frontend)
- [Architecture & Structure](#-architecture--structure)
- [Stripe Payments (optional)](#-stripe-payments-optional)
- [Testing](#-testing)
- [Troubleshooting](#-troubleshooting)
- [License](#-license)

---

## Prerequisites
- Java 17+
- Maven 3.9+
- (optional) MySQL 8+
- (optional) Stripe account for payment testing

---

## Profiles & Config
Two main profiles are provided:

1. **h2** – quick run without DB setup (recommended for evaluation)
2. **dev** – run with MySQL

Relevant variables:
- `DB_USER`, `DB_PASS`
- `JWT_SECRET`, `JWT_EXPIRATION`
- `STRIPE_SECRET_KEY`, `STRIPE_WEBHOOK_SECRET`

---

## Quick Run (H2)
\`\`\`bash
# Clone repo
git clone https://github.com/<user>/<repo>.git
cd <repo>

# Run with H2 profile
mvn -Dspring-boot.run.profiles=h2 spring-boot:run
\`\`\`

- Backend: [http://localhost:8080](http://localhost:8080)
- H2 console: [http://localhost:8080/h2](http://localhost:8080/h2)

---

## Run with MySQL (dev profile)
1. Create database:
   \`\`\`sql
   CREATE DATABASE ticketsDB CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
   \`\`\`

2. Set environment variables:
   \`\`\`bash
   export DB_USER=dev_user
   export DB_PASS=dev_pass
   export JWT_SECRET=YourVerySecretKey
   export JWT_EXPIRATION=86400000
   export STRIPE_SECRET_KEY=sk_test_xxx
   export STRIPE_WEBHOOK_SECRET=whsec_xxx
   \`\`\`

3. Run:
   \`\`\`bash
   mvn -Dspring-boot.run.profiles=dev spring-boot:run
   \`\`\`

---

## Authentication & JWT
- Authentication via JWT.
- On login, server returns a token used in header:  
  \`Authorization: Bearer <token>\`

---

## Functional Flow (search → pending reservation → payment)
1. Search flights
2. Create **pending reservation** (locks seats temporarily)
3. Confirm reservation
4. (Optional) Pay with Stripe Checkout
5. Seats are automatically released when expired
6. Concurrency control: \`@Version\` on \`Seat\`

---

## API Examples (curl)

### 1) Register
\`\`\`bash
curl -X POST http://localhost:8080/auth/register \
-H "Content-Type: application/json" \
-d '{"email":"user@test.com","password":"Passw0rd!","fullName":"Test User"}'
\`\`\`

### 2) Login (get JWT)
\`\`\`bash
curl -X POST http://localhost:8080/auth/login \
-H "Content-Type: application/json" \
-d '{"email":"user@test.com","password":"Passw0rd!"}'
# Response: { "token": "..." }
\`\`\`

### 3) Search flights
\`\`\`bash
curl -X POST http://localhost:8080/flights/search \
-H "Content-Type: application/json" \
-d '{"from":"Bucharest","to":"London","date":"2025-10-15","seats":2}'
\`\`\`

### 4) Pending reservation
\`\`\`bash
curl -X POST http://localhost:8080/reservations/pending \
-H "Authorization: Bearer <JWT>" \
-H "Content-Type: application/json" \
-d '{"flightId": 1, "seatCount": 2}'
\`\`\`

### 5) Confirm reservation
\`\`\`bash
curl -X POST http://localhost:8080/reservations/confirm \
-H "Authorization: Bearer <JWT>" \
-H "Content-Type: application/json" \
-d '{"pendingReservationId": 123}'
\`\`\`

### 6) Stripe checkout session (optional)
\`\`\`bash
curl -X POST http://localhost:8080/api/payment/create-checkout-session \
-H "Authorization: Bearer <JWT>" \
-H "Content-Type: application/json" \
-d '{"reservationId": 456, "successUrl":"http://localhost:3000/success","cancelUrl":"http://localhost:3000/cancel"}'
\`\`\`

---

## Seed Data
- Controlled by: \`seed.csv.enabled=true\`
- Demo flights loaded at startup.

---

## H2 Console
- URL: [http://localhost:8080/h2](http://localhost:8080/h2)
- JDBC: \`jdbc:h2:mem:fb;MODE=MySQL;DB_CLOSE_DELAY=-1;DATABASE_TO_UPPER=false\`
- User: \`sa\` | Password: *(empty)*

---

## CORS & Frontend
- Configured in \`WebConfig\` + \`app.cors.allowed-origins\`
- Default: \`http://localhost:3000\`

---

## Architecture & Structure
- **Layers**: \`web → app → domain → infra\`
- **Security**: JWT
- **Payments**: Stripe integration
- **Reservations**: Pending/Final with concurrency
- **Specifications**: flight search filtering

---

## Stripe Payments (optional)
1. Set \`app.payments.enabled=true\`
2. Add \`STRIPE_SECRET_KEY\`, \`STRIPE_WEBHOOK_SECRET\`
3. Run:
   \`\`\`bash
   stripe listen --forward-to localhost:8080/api/payment/webhook
   \`\`\`

---

## Troubleshooting
- **Empty JWT key** → set \`JWT_SECRET\`
- **MySQL auth error** → check \`DB_USER\` / \`DB_PASS\`
- **CORS issue** → add frontend origin to \`app.cors.allowed-origins\`
- **H2 console missing** → ensure \`h2\` profile is active

---

## License
Educational project. Can be extended with MIT/Apache 2.0 license.  
