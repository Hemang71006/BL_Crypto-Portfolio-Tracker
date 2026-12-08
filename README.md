# Crypto Portfolio Tracker

A production-style REST backend for tracking cryptocurrency holdings, prices, transactions, alerts and portfolio performance, built with **Spring Boot 3.5** and **MongoDB**.

![Java](https://img.shields.io/badge/Java-17-orange)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.5.16-brightgreen)
![MongoDB](https://img.shields.io/badge/MongoDB-7.x-green)
![Maven](https://img.shields.io/badge/build-Maven-blue)
![Tests](https://img.shields.io/badge/tests-462%20passing-success)

---

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Tech Stack](#tech-stack)
- [Architecture](#architecture)
  - [Layered Design](#layered-design)
  - [Request Flow](#request-flow)
  - [Data Model](#data-model)
  - [Indexing & Query Optimization](#indexing--query-optimization)
  - [Validation & Error Handling](#validation--error-handling)
- [Project Structure](#project-structure)
- [Getting Started](#getting-started)
  - [Prerequisites](#prerequisites)
  - [Clone the Repository](#clone-the-repository)
  - [Configure MongoDB](#configure-mongodb)
  - [Run the Application](#run-the-application)
  - [Build the JAR](#build-the-jar)
- [Seed Data](#seed-data)
- [API Reference](#api-reference)
  - [Users](#users)
  - [Coins](#coins)
  - [Prices](#prices)
  - [Holdings](#holdings)
  - [Portfolio & Analytics](#portfolio--analytics)
  - [Dashboard](#dashboard)
  - [Alerts](#alerts)
  - [Transactions](#transactions)
  - [Watchlist](#watchlist)
  - [Example Requests](#example-requests)
- [Testing](#testing)
- [Error Responses](#error-responses)
- [Development Workflow](#development-workflow)
- [Author](#author)

---

## Overview

Crypto Portfolio Tracker is a layered Spring Boot application that exposes a JSON REST API backed by MongoDB. It models the full lifecycle of a crypto portfolio:

1. A user registers with a securely hashed password.
2. Coins are maintained in a master catalogue.
3. Current and historical prices are recorded per coin.
4. Holdings (individual purchases) are stored and aggregated into a portfolio.
5. Profit/loss analytics and a consolidated dashboard are derived from that valuation.
6. Transactions, price alerts and watchlists complete the tracking experience.

The codebase emphasizes clean layering, DTO-based request/response contracts, Bean Validation at the API boundary, centralized exception handling, indexed MongoDB access and database-side aggregation for performance.

> **Branch note:** the runnable source code is maintained on the `develop` branch. This `main` branch hosts the project overview and README. Check out `develop` before building or running the application.

---

## Features

- **User management** — registration, profile read/update/delete, BCrypt password hashing, unique email enforcement and a UTF-8-aware 72-byte password limit (the BCrypt input limit).
- **Coin master data** — CRUD for supported coins with unique symbols and normalized symbols, plus protected deletion when holdings, prices, alerts, transactions or watchlists still reference the coin.
- **Price management** — one current price document per coin (upsert semantics), bulk price listing and per-coin price history.
- **Historical dataset seeding** — a CSV dataset is loaded on startup only when the price-history collection is empty.
- **Holdings** — one document per purchase, validated user/coin references, symbol normalization and ownership checks.
- **Portfolio valuation** — MongoDB aggregation groups holdings per coin and computes quantity and invested amount in the database.
- **Profit/loss analytics** — per-coin performance, best and worst performers, percentage returns.
- **Dashboard** — consolidated portfolio value, invested amount, profit/loss, position count, transaction count, active alerts, watchlist size and top performer.
- **Price alerts** — create, list, update, delete and evaluate ABOVE/BELOW thresholds against the latest prices; evaluation only loads prices for coins that actually have active alerts.
- **Transactions** — buy/sell ledger with fees, newest-first history, per-coin filtering and ownership enforcement.
- **Watchlists** — add/remove/read followed coins per user.
- **Consistent API errors** — validation details, 404 for missing resources, 409 for duplicates/integrity conflicts and 403 for cross-user access attempts.
- **Optimized MongoDB access** — compound and multikey indexes, count queries instead of list scans, and aggregation pipelines with `$toDecimal` conversions.

---

## Tech Stack

| Layer | Technology |
|---|---|
| Language | Java 17 |
| Framework | Spring Boot 3.5.16 |
| Web | Spring MVC (`spring-boot-starter-web`) |
| Persistence | Spring Data MongoDB |
| Database | MongoDB |
| Validation | Jakarta Bean Validation (`spring-boot-starter-validation`) |
| Security | `spring-security-crypto` (BCrypt only; no auth filter chain) |
| Build | Maven |
| Testing | JUnit 5, Mockito, AssertJ, MockMvc, `@DataMongoTest`, `@SpringBootTest` |

---

## Architecture

### Layered Design

```text
┌──────────────────────────────────────────────────────────────┐
│                        HTTP Client                           │
└───────────────────────────────┬──────────────────────────────┘
                                │ JSON over HTTP
┌───────────────────────────────▼──────────────────────────────┐
│  Controller layer                                            │
│  REST endpoints, @Valid request binding, HTTP status codes   │
└───────────────────────────────┬──────────────────────────────┘
                                │ DTOs
┌───────────────────────────────▼──────────────────────────────┐
│  Service layer                                               │
│  Business rules, ownership checks, normalization, mapping    │
└───────────────────────────────┬──────────────────────────────┘
                                │ Documents / projections
┌───────────────────────────────▼──────────────────────────────┐
│  Repository layer                                            │
│  Spring Data MongoDB interfaces, derived queries, aggregation│
└───────────────────────────────┬──────────────────────────────┘
                                │ MongoDB driver
┌───────────────────────────────▼──────────────────────────────┐
│  MongoDB collections                                         │
│  users, coins, prices, price_history, holdings, transactions,│
│  alerts, watchlists                                          │
└──────────────────────────────────────────────────────────────┘
```

Cross-cutting concerns:

- **DTOs** (`dto/request`, `dto/response`) isolate the API contract from persistence documents.
- **Validation** (`validation/`) adds a custom `@MaxUtf8Bytes` constraint for BCrypt's byte limit.
- **Exceptions** (`exception/`) and `GlobalExceptionHandler` centralize error mapping.
- **Bootstrap** (`bootstrap/PriceHistorySeeder`) loads the CSV dataset once.
- **Config** (`config/PasswordEncoderConfig`) provides the BCrypt encoder.

### Request Flow

```text
Client
  └─> Controller            validates the request body / path variables
        └─> Service         enforces business rules and ownership
              └─> Repository loads or writes documents
                    └─> MongoDB
        <─ DTO response mapping
  <─ JSON response with an appropriate HTTP status
```

Errors raised anywhere in the chain are converted by `GlobalExceptionHandler` into a uniform `ErrorResponse` payload.

### Data Model

| Collection | Document | Purpose | Key indexes |
|---|---|---|---|
| `users` | `User` | Registered users, BCrypt password hash | unique `email` |
| `coins` | `Coin` | Coin master catalogue | unique `symbol` |
| `prices` | `CoinPrice` | Latest price per coin | unique `coinId` |
| `price_history` | `PriceHistory` | Historical price samples | unique `(coinId, recordedAt)`, `coinId` |
| `holdings` | `Holding` | Individual purchases per user | `(userId, coinId)`, `(userId, buyDate)`, `coinId` |
| `transactions` | `Transaction` | Buy/sell ledger per user | `(userId, transactedAt)`, `(userId, coinId, transactedAt)`, `coinId` |
| `alerts` | `Alert` | Price threshold alerts per user | `(userId, active)`, `coinId` |
| `watchlists` | `Watchlist` | Followed coins per user | unique `userId`, multikey `coinIds` |

Ownership is enforced in the service layer: resources addressed by `userId` are only returned or modified when their stored `userId` matches the path owner.

### Indexing & Query Optimization

- **Compound indexes** cover the dominant read patterns:
  - holdings by user and coin, and user holdings ordered by buy date;
  - transactions by user ordered by time, and per-coin history ordered by time;
  - alerts by user and active flag;
  - price history by coin and timestamp.
- **Unique indexes** protect user emails, coin symbols, current price per coin, watchlist per user and historical sample uniqueness.
- **Multikey index** on `Watchlist.coinIds` supports coin-reference checks.
- **Database-side counts** (`countByUserId`, `countByUserIdAndActiveTrue`) power the dashboard without loading documents.
- **Targeted price lookup** in alert evaluation uses `findByCoinIdIn` for only the coins with active alerts.
- **Aggregation pipeline** in `HoldingRepository` performs `$match`, `$group`, `$sum`, `$project` and `$sort` inside MongoDB. Because Spring Data MongoDB persists `BigDecimal` values as strings, the pipeline converts them with `$toDecimal` before `$multiply` and `$sum`.
- **Referential integrity checks** use `MongoTemplate.count(...)` against known collections before a coin is deleted.

### Validation & Error Handling

- Request DTOs use `@NotBlank`, `@NotNull`, `@DecimalMin`, `@Digits`, `@Pattern`, `@Size` and the custom `@MaxUtf8Bytes`.
- Password input is limited to **72 UTF-8 bytes** to match BCrypt's truncation boundary, while still requiring at least 8 characters.
- `GlobalExceptionHandler` maps:
  - validation failures → `400` with field-level details;
  - missing resources → `404`;
  - duplicate resources / data-integrity conflicts / resources in use → `409`;
  - cross-user access attempts → `403`;
  - unexpected failures → `500` without leaking internals.

---

## Project Structure

```text
BL_Crypto_Portfolio_Tracker/
├── pom.xml
├── README.md
└── src/
    ├── main/
    │   ├── java/com/example/cryptotracker/
    │   │   ├── CryptoTrackerApplication.java
    │   │   ├── bootstrap/          # CSV price-history seeding
    │   │   ├── config/             # Password encoder configuration
    │   │   ├── controller/         # REST controllers
    │   │   ├── dto/
    │   │   │   ├── request/        # Validated request bodies
    │   │   │   └── response/       # API response records
    │   │   ├── exception/          # Domain exceptions + global handler
    │   │   ├── model/              # MongoDB documents
    │   │   ├── repository/         # Spring Data repositories + projections
    │   │   ├── service/            # Service contracts
    │   │   │   └── impl/           # Service implementations
    │   │   └── validation/         # Custom UTF-8 byte-length constraint
    │   └── resources/
    │       ├── application.properties
    │       └── data/price_history.csv
    └── test/
        └── java/com/example/cryptotracker/
            ├── bootstrap/          # Seeder tests
            ├── config/             # Encoder tests
            ├── controller/         # MockMvc controller tests
            ├── dto/                # DTO validation/record tests
            ├── exception/          # Exception handler tests
            ├── integration/        # Full-stack API integration tests
            ├── model/              # Document/index tests
            ├── repository/         # MongoDB integration tests
            └── service/            # Mockito service tests
```

---

## Getting Started

### Prerequisites

- **JDK 17** or newer
- **Maven 3.9+** (or the Maven wrapper if present)
- **MongoDB 6/7** running locally, in Docker, or reachable through a connection URI

### Clone the Repository

```bash
git clone https://github.com/Hemang71006/BL_Crypto-Portfolio-Tracker.git
cd BL_Crypto-Portfolio-Tracker
git checkout develop
```

The application source lives on `develop`; `main` only carries the project README.

### Configure MongoDB

Start a local MongoDB instance with Docker:

```bash
docker run -d --name crypto-mongo -p 27017:27017 mongo:7
```

Or use an existing MongoDB deployment and provide its URI through an environment variable:

```powershell
# PowerShell
$env:MONGODB_URI = "mongodb://localhost:27017"
$env:MONGODB_DATABASE = "crypto_portfolio_tracker"
```

```bash
# Bash
export MONGODB_URI="mongodb://localhost:27017"
export MONGODB_DATABASE="crypto_portfolio_tracker"
```

Configuration is read from `src/main/resources/application.properties`:

| Property | Environment variable | Default |
|---|---|---|
| `spring.data.mongodb.uri` | `MONGODB_URI` | `mongodb://localhost:27017` |
| `spring.data.mongodb.database` | `MONGODB_DATABASE` | `crypto_portfolio_tracker` |
| `server.port` | `SERVER_PORT` | `8080` |
| `spring.data.mongodb.auto-index-creation` | — | `true` |

No credentials are committed to the repository; connection details are supplied at runtime.

### Run the Application

```bash
mvn spring-boot:run
```

The API is then available at `http://localhost:8080`.

### Build the JAR

```bash
mvn clean package
java -jar target/crypto-tracker-0.0.1-SNAPSHOT.jar
```

---

## Seed Data

`src/main/resources/data/price_history.csv` contains historical price samples. On startup, `PriceHistorySeeder` checks whether the `price_history` collection is empty and, only then, imports the dataset. Restarting the application does not duplicate records, and the unique `(coinId, recordedAt)` index protects sample integrity.

---

## API Reference

Base URL: `http://localhost:8080`

### Users

| Method | Path | Description |
|---|---|---|
| `POST` | `/users/register` | Register a user |
| `GET` | `/users/{id}` | Get a user by id |
| `PUT` | `/users/{id}` | Update a user |
| `DELETE` | `/users/{id}` | Delete a user |

### Coins

| Method | Path | Description |
|---|---|---|
| `POST` | `/coins` | Create a coin |
| `GET` | `/coins` | List coins |
| `GET` | `/coins/{id}` | Get a coin by id |
| `PUT` | `/coins/{id}` | Update a coin |
| `DELETE` | `/coins/{id}` | Delete a coin (409 if still referenced) |

### Prices

| Method | Path | Description |
|---|---|---|
| `PUT` | `/coins/{coinId}/price` | Create or update the current price |
| `GET` | `/coins/{coinId}/price` | Get the current price |
| `GET` | `/prices` | List all current prices |
| `GET` | `/coins/{coinId}/price/history` | Get historical prices for a coin |

### Holdings

| Method | Path | Description |
|---|---|---|
| `POST` | `/users/{userId}/holdings` | Record a purchase |
| `GET` | `/users/{userId}/holdings` | List a user's holdings |
| `PUT` | `/users/{userId}/holdings/{holdingId}` | Update a holding |
| `DELETE` | `/users/{userId}/holdings/{holdingId}` | Delete a holding |

### Portfolio & Analytics

| Method | Path | Description |
|---|---|---|
| `GET` | `/users/{userId}/portfolio` | Aggregated portfolio valuation |
| `GET` | `/users/{userId}/analytics/profit-loss` | Profit/loss and best/worst performers |

### Dashboard

| Method | Path | Description |
|---|---|---|
| `GET` | `/users/{userId}/dashboard` | Consolidated portfolio and activity snapshot |

### Alerts

| Method | Path | Description |
|---|---|---|
| `POST` | `/users/{userId}/alerts` | Create a price alert |
| `GET` | `/users/{userId}/alerts` | List a user's alerts |
| `PUT` | `/users/{userId}/alerts/{alertId}` | Update an alert |
| `DELETE` | `/users/{userId}/alerts/{alertId}` | Delete an alert |
| `POST` | `/users/{userId}/alerts/evaluate` | Evaluate active alerts against current prices |

### Transactions

| Method | Path | Description |
|---|---|---|
| `POST` | `/users/{userId}/transactions` | Record a buy/sell transaction |
| `GET` | `/users/{userId}/transactions` | List a user's transactions (newest first) |
| `GET` | `/users/{userId}/transactions/coin/{coinId}` | List a user's transactions for one coin |
| `GET` | `/users/{userId}/transactions/{transactionId}` | Get one transaction |
| `DELETE` | `/users/{userId}/transactions/{transactionId}` | Delete a transaction |

### Watchlist

| Method | Path | Description |
|---|---|---|
| `GET` | `/users/{userId}/watchlist` | Get the watchlist |
| `POST` | `/users/{userId}/watchlist` | Add a coin to the watchlist |
| `DELETE` | `/users/{userId}/watchlist/{coinId}` | Remove a coin from the watchlist |

### Example Requests

Register a user:

```bash
curl -X POST http://localhost:8080/users/register \
  -H "Content-Type: application/json" \
  -d '{"name":"Ravi","email":"ravi@mail.com","password":"password123"}'
```

Create a coin and record its price:

```bash
curl -X POST http://localhost:8080/coins \
  -H "Content-Type: application/json" \
  -d '{"symbol":"BTC","name":"Bitcoin","category":"Store of Value"}'

curl -X PUT http://localhost:8080/coins/BTC/price \
  -H "Content-Type: application/json" \
  -d '{"price":65000,"currency":"USD","source":"manual"}'
```

Record a purchase and read the portfolio:

```bash
curl -X POST http://localhost:8080/users/{userId}/holdings \
  -H "Content-Type: application/json" \
  -d '{"coinId":"BTC","quantity":0.5,"buyPrice":45000,"buyDate":"2026-01-01"}'

curl http://localhost:8080/users/{userId}/portfolio
curl http://localhost:8080/users/{userId}/dashboard
```

Record a transaction and add a watchlist entry:

```bash
curl -X POST http://localhost:8080/users/{userId}/transactions \
  -H "Content-Type: application/json" \
  -d '{"coinId":"BTC","type":"BUY","quantity":0.5,"price":45000,"fee":10,"transactedAt":"2026-01-01T10:00:00","notes":"initial buy"}'

curl -X POST http://localhost:8080/users/{userId}/watchlist \
  -H "Content-Type: application/json" \
  -d '{"coinId":"BTC"}'
```

Create and evaluate an alert:

```bash
curl -X POST http://localhost:8080/users/{userId}/alerts \
  -H "Content-Type: application/json" \
  -d '{"coinId":"BTC","targetPrice":70000,"condition":"ABOVE"}'

curl -X POST http://localhost:8080/users/{userId}/alerts/evaluate
```

Attempting to delete a coin that is still referenced returns `409 Conflict` with the referencing collections in the message.

---

## Testing

Run the full suite:

```bash
mvn clean test
```

The project currently contains **462 tests**, all passing:

| Test type | What it covers |
|---|---|
| Unit / service tests | Business rules with Mockito |
| DTO tests | Validation constraints and response records |
| Controller tests | MockMvc request/response contracts and status codes |
| Repository tests | Real MongoDB queries with `@DataMongoTest` |
| Integration tests | Full Spring context, indexes and end-to-end API flow |

Repository and integration tests use an isolated database:

```text
crypto_portfolio_tracker_test
```

They require a reachable MongoDB instance. To run a single test class:

```bash
mvn -Dtest=ApiIntegrationTest test
```

---

## Error Responses

All errors share a consistent `ErrorResponse` shape:

```json
{
  "timestamp": "2026-12-08T14:30:00",
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "path": "/users/register",
  "fieldErrors": {
    "password": "Password must be at most 72 bytes when UTF-8 encoded"
  }
}
```

| Status | Meaning |
|---|---|
| `400` | Validation failure or malformed request body |
| `403` | Attempt to read or modify another user's resource |
| `404` | User, coin, holding, alert, transaction or price not found |
| `409` | Duplicate resource, data-integrity conflict or coin still in use |
| `500` | Unexpected server error (internals are not exposed) |

---

## Development Workflow

- `main` — project overview and README.
- `develop` — integrated application source.
- `feature/UCxx-*` — isolated feature branches merged into `develop`.

Typical loop:

```bash
git checkout develop
git pull
git checkout -b feature/UCxx-SomeFeature
mvn clean test
git commit -m "[Hemang]: Add some feature"
git push -u origin feature/UCxx-SomeFeature
```

Conventions:

- Commit messages use the `[Hemang]: ...` prefix.
- New Java files keep imports first, then the project Javadoc header, then meaningful comments.
- `.env` files, credentials and generated build output are never committed.

---

## Author

**Hemang** — Bridgelabz Java / Spring Boot training project.
