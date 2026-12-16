# TechSupply: Inventory Management API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.4-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?logo=flyway&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)

A secured REST API for managing a business's inventory: product catalog, categories, price history, stock levels and a full audit trail of stock movements. Built with Java 21 and Spring Boot, with JWT authentication and role-based authorization.

**[Live Swagger UI](https://techsupply-api.onrender.com/swagger-ui/index.html)** | **Base URL:** `https://techsupply-api.onrender.com/api/v1`

---

## Table of Contents

- [Try It Live](#try-it-live)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Database Design](#database-design)
- [Authentication and Authorization](#authentication-and-authorization)
- [API Endpoints](#api-endpoints)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Docker](#docker)
- [Project Status](#project-status)
- [Author](#author)

---

## Try It Live

The API is deployed on Render. You can explore it in a couple of minutes using a demo account.

> **Note:** The app runs on a free tier, so the first request after a period of inactivity can take 30-60 seconds while the service wakes up.

### 1. Log in with the demo account

Open the [Swagger UI](https://techsupply-api.onrender.com/swagger-ui/index.html), expand `POST /api/v1/auth/login`, click **Try it out**, and send:

```json
{
  "email": "demo@techsupply.dev",
  "password": "Demo1234!"
}
```

### 2. Authorize

Copy the token from the response, click **Authorize** at the top right of Swagger, paste the token, and confirm.

### 3. Explore

Call the `GET` endpoints for categories, products, prices, inventory and stock movements.

The demo account has the **Employee** role. It can view all data and record stock movements, but it cannot create or modify categories, products or prices, and it cannot manage users. See the [permissions table](#role-permissions) for details.

### Want full access?

Contact me, and I'll create a **Manager** account for you so you can try every business endpoint.

### Using curl

```bash
# Log in
curl -X POST https://techsupply-api.onrender.com/api/v1/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"demo@techsupply.dev","password":"Demo1234!"}'

# Call a protected endpoint with the returned token
curl https://techsupply-api.onrender.com/api/v1/products \
  -H "Authorization: Bearer <your-jwt-token>"
```

---

## Features

- **Authentication:** JWT-based login with BCrypt-hashed passwords.
- **Role-based authorization:** `ADMIN`, `MANAGER`, `EMPLOYEE` and `CUSTOMER` roles enforced at the method level.
- **Category management:** create, retrieve, update and deactivate categories.
- **Product management:** create, retrieve, update and deactivate products.
- **Pricing:** set prices and retrieve both the current price and the full price history.
- **Inventory tracking:** stock quantities and reorder levels per product.
- **Stock movement audit trail:** every change records the movement type, quantity, previous and new quantity, reason and the responsible user.
- **Pagination:** supported on collection endpoints.
- **Interactive API docs:** OpenAPI specification with Swagger UI.
- **Versioned database migrations:** schema managed by Flyway.

---

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5.4 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA / Hibernate | Persistence and ORM |
| MySQL | Relational database |
| Flyway | Database migrations |
| Spring Security | Authentication and authorization |
| JWT | Stateless token-based authentication |
| BCrypt | Password hashing |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Springdoc OpenAPI | API documentation |
| JUnit 5, Mockito, AssertJ | Testing |
| Maven | Build and dependency management |
| Docker | Containerization |

---

## Architecture

TechSupply is a monolithic Spring Boot application organized **by feature** rather than by technical layer. Each feature package keeps its own controllers, services, repositories, entities and DTOs together.

| Package | Responsibility |
|---|---|
| `category` | Product categories |
| `product` | Product catalog |
| `productprice` | Price records and history |
| `inventory` | Stock quantities and reorder levels |
| `stockmovement` | Stock change history |
| `user` | Accounts, roles, authentication and security configuration |
| `common` | Shared components |

This keeps related business logic in one place while staying simple to navigate and maintain.

---

## Database Design

TechSupply uses MySQL with Flyway-managed schema migrations.

```mermaid
erDiagram
    CATEGORIES ||--o{ PRODUCTS : contains
    PRODUCTS ||--o{ PRODUCT_PRICES : "has price history"
    PRODUCTS ||--o| INVENTORY : "tracked by"
    INVENTORY ||--o{ STOCK_MOVEMENTS : records
    USERS ||--o{ STOCK_MOVEMENTS : performs
```

| Table | Responsibility |
|---|---|
| `users` | User accounts, credentials and roles |
| `categories` | Product categories |
| `products` | Product information |
| `product_prices` | Price records and price history |
| `inventory` | Current stock quantities and reorder levels |
| `stock_movements` | Inventory changes and the users responsible |

### Design decisions

- **Monetary precision:** prices use `DECIMAL(12,2)`.
- **Data integrity at the database level:** inventory quantities and reorder levels have non-negative constraints, and stock movement quantities must be greater than zero.
- **Referential integrity:** foreign keys link stock movements to both inventory records and users.
- **Indexing:** `product_prices.product_id` is indexed to support price lookups.
- **Schema safety:** Flyway applies versioned migrations, and Hibernate runs with `ddl-auto: validate` so entity mappings are checked against the real schema.

---

## Authentication and Authorization

TechSupply uses Spring Security with stateless JWT authentication.

### Flow

1. A user logs in with their credentials.
2. The application issues a signed JWT.
3. The client sends the token on protected requests:
   ```http
   Authorization: Bearer <your-jwt-token>
   ```
4. A JWT authentication filter validates the token and loads the user's authorities.
5. Spring Security establishes the authentication context.
6. Method-level authorization rules decide whether the operation is allowed.

Passwords are hashed with BCrypt, and sessions are stateless.

### Account creation

There is no open self-service sign-up. User accounts are created by an administrator, and an admin account is seeded on first startup from environment variables.

### Role permissions

| Operation | Admin | Manager | Employee | Customer |
|---|:---:|:---:|:---:|:---:|
| Create user accounts | Yes | No | No | No |
| View categories | Yes | Yes | Yes | No |
| Create, update, deactivate categories | Yes | Yes | No | No |
| View products | Yes | Yes | Yes | No |
| Create, update, deactivate products | Yes | Yes | No | No |
| Set product prices | Yes | Yes | No | No |
| View current prices and history | Yes | Yes | Yes | No |
| View inventory | Yes | Yes | Yes | No |
| Record stock movements | Yes | Yes | Yes | No |
| View stock movement history | Yes | Yes | Yes | No |

The `CUSTOMER` role is defined in the application but has no access to the internal feature endpoints.

### Public endpoints

| Path | Purpose |
|---|---|
| `/` | Redirects to Swagger UI |
| `/health` | Health check |
| `/swagger-ui/**`, `/v3/api-docs/**` | API documentation |
| `/api/v1/auth/login` | Login |

Everything else requires a valid JWT.

---

## API Endpoints

All endpoints use the `/api/v1` base path. The full, always-current reference is in the [Swagger UI](https://techsupply-api.onrender.com/swagger-ui/index.html).

### Authentication

| Method | Endpoint | Description | Access |
|---|---|---|---|
| POST | `/auth/login` | Authenticate and receive a JWT | Public |
| POST | `/auth/register` | Create a user account | Admin |

### Categories

| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| POST | `/categories` | Create a category | Manager |
| GET | `/categories` | List categories | Employee |
| GET | `/categories/{id}` | Get a category | Employee |
| PUT | `/categories/{id}` | Update a category | Manager |
| PATCH | `/categories/{id}/deactivate` | Deactivate a category | Manager |

### Products

| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| POST | `/products` | Create a product | Manager |
| GET | `/products` | List products | Employee |
| GET | `/products/{id}` | Get a product | Employee |
| PUT | `/products/{id}` | Update a product | Manager |
| PATCH | `/products/{id}/deactivate` | Deactivate a product | Manager |

### Product pricing

| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| POST | `/product-prices` | Set a product price | Manager |
| GET | `/products/{productId}/price` | Get the current price | Employee |
| GET | `/products/{productId}/price-history` | Get price history | Employee |

### Inventory

| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| GET | `/inventory` | List inventory records | Employee |
| GET | `/inventory/{productId}` | Get inventory for a product | Employee |

### Stock movements

| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| POST | `/stock-movements` | Record a stock movement | Employee |
| GET | `/stock-movements` | List stock movement history | Employee |
| GET | `/stock-movements/{movementId}` | Get a stock movement | Employee |
| GET | `/products/{productId}/stock-movements` | Movements for a product | Employee |

---

## Getting Started

### Prerequisites

- Java 21
- MySQL
- Git

Maven is not required separately because the project includes the Maven Wrapper.

### 1. Clone the repository

```bash
git clone https://github.com/ekabotdev/tech-supply-inventory-management-api.git
cd tech-supply-inventory-management-api
```

### 2. Create the database

```sql
CREATE DATABASE techsupplydb;
```

### 3. Configure environment variables

Required:

```env
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

Optional:

```env
DB_URL=jdbc:mysql://localhost:3306/techsupplydb
ADMIN_USERNAME=admin
ADMIN_EMAIL=admin@example.com
ADMIN_PASSWORD=replace_with_a_strong_password
```

Use `.env.example` as a reference. Spring Boot does not load `.env` files automatically, so set these in your terminal, operating system or IDE run configuration. Never commit real credentials.

### 4. Run the application

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

Flyway applies the database migrations on startup, and the API is available at `http://localhost:8080`.

### API documentation locally

| Resource | URL |
|---|---|
| Swagger UI | http://localhost:8080/swagger-ui/index.html |
| OpenAPI spec | http://localhost:8080/v3/api-docs |

---

## Running Tests

Run the full Maven verification lifecycle:

```bash
# Linux / macOS
./mvnw clean verify

# Windows
mvnw.cmd clean verify
```

The project includes unit tests covering category, product, product pricing, inventory and stock movement functionality, using JUnit 5, Mockito and AssertJ.

---

## Docker

A multi-stage Dockerfile is included. The runtime image uses Java 21 and runs as a non-root user.

```bash
docker build -t techsupply:latest .
```

When running the container, provide the database and JWT environment variables and make sure the MySQL database is reachable from the container.

---

## Project Status

TechSupply is an actively developed backend portfolio project with a public deployment. The current scope is the core inventory management MVP: authentication, categories, products, pricing, inventory tracking and stock movement history.

### Planned improvements

- Expanded integration testing
- Additional security and authorization testing
- Improved operational monitoring
- Reporting and inventory analytics
- Concurrency on stock movements

---

## Author

**ekabotdev**
Backend Developer | Java | Spring Boot | MySQL

[GitHub](https://github.com/ekabotdev) | [Project Repository](https://github.com/ekabotdev/tech-supply-inventory-management-api)