# TechSupply: Inventory Management API

![Java](https://img.shields.io/badge/Java-21-orange?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.5.4-6DB33F?logo=springboot&logoColor=white)
![MySQL](https://img.shields.io/badge/MySQL-8-4479A1?logo=mysql&logoColor=white)
![Flyway](https://img.shields.io/badge/Flyway-migrations-CC0200?logo=flyway&logoColor=white)
![JWT](https://img.shields.io/badge/Auth-JWT-000000?logo=jsonwebtokens&logoColor=white)
![Docker](https://img.shields.io/badge/Docker-ready-2496ED?logo=docker&logoColor=white)

A secured REST API for managing a business's inventory: product catalog, categories, price history, stock levels and a full audit trail of stock movements. Built with Java 21 and Spring Boot, with JWT authentication and role-based authorization.

**[Live Swagger UI](https://techsupply-api.onrender.com/swagger-ui/index.html)** | **Base URL:** `https://techsupply-api.onrender.com/api/v1`

![Swagger UI showing the TechSupply API endpoints](docs/images/swagger-ui.png)

---


## Table of Contents

- [Try It Live](#try-it-live)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Architecture](#architecture)
- [Database Design](#database-design)
- [Authentication and Authorization](#authentication-and-authorization)
- [API Endpoints](#api-endpoints)
- [Pagination and Sorting](#pagination-and-sorting)
- [Error Responses](#error-responses)
- [Example: Recording a Stock Movement](#example-recording-a-stock-movement)
- [Getting Started](#getting-started)
- [Running Tests](#running-tests)
- [Docker](#docker)
- [Deployment](#deployment)
- [Project Status](#project-status)
- [Author and Contact](#author-and-contact)

---

## Try It Live

The API is deployed on Render. You can explore it in a couple of minutes using a demo account.

> **Note:** The app runs on a free tier, so the first request after a period of inactivity can take 30-60 seconds while the service wakes up.
>
> The live database holds **demo data**. Anyone with the demo account can record stock movements, so values may change and the data may be reset at any time.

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

Email me at [ekabotdev@gmail.com](mailto:ekabotdev@gmail.com) or message me on [LinkedIn](https://www.linkedin.com/in/ekabotdev), and I'll create a **Manager** account for you so you can try every business endpoint.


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

## API Testing with Postman

You can explore and test the TechSupply REST API using the public Postman collection.

[**Open TechSupply  API Collection**](https://www.postman.com/ekabotdev-3407354/workspace/tech-supply-public-api-portfolio/collection/53945396-b243a0d5-cb77-4dc3-9f39-cbfb874b5679?action=share&source=copy-link&creator=53945396)

### Getting Started

1. Open the public Postman collection using the link above.
2. Fork or import the collection into your Postman workspace.
3. Create an environment named `Tech Supply - Public Testing`.
4. Configure the following environment variables:

| Variable      | Value                                 |
| ------------- | ------------------------------------- |
| `baseUrl`     | `https://techsupply-api.onrender.com` |
| `apiVersion`  | `/api/v1`                             |
| `accessToken` | Leave empty                           |

5. Select the `Tech Supply - Public Testing` environment.
6. Open the **Authentication** folder and send the `Login User` request using the public demo credentials documented in the Demo Account section.
7. The login script automatically saves the JWT access token to the active environment.
8. You can now execute the protected API requests.

### Available API Operations

The collection is organized into the following areas:

- **Authentication:** User login.
- **Users:** User-related operations.
- **Product Catalog:** Categories, products, and product pricing.
- **Inventory:** Inventory records and stock levels.
- **Stock Movements:** Record and retrieve stock movements.
- **Dashboard:** Inventory overview.
- **Error Scenarios:** Explore API error responses and access restrictions.

### Important Notes

- The API is hosted on Render. After inactivity, the first request may take approximately 30–60 seconds while the service wakes up.
- The demo account has EMPLOYEE permissions. Demo account can only access read-only endpoints and can also record stockmovements.
- The live database contains demo data. Recording stock movements changes shared data, which may also be reset.
- Never share private credentials, JWT access tokens, or production secrets.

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
- **Containerized and deployed:** multi-stage Docker build, deployed on Render with a database on TiDB Cloud.

---

## AI-Powered Product Suggestions

TechSupply integrates Google Gemini through Spring AI to assist managers with creating product catalog entries.

Managers can submit a rough product description and receive AI-generated suggestions for:

- **Product Name** – A clear, professional product name.
- **Product Description** – A concise and informative description.
- **Product Category** – A suggested category selected from the system's active categories.

The generated suggestions are returned to the client for review. They are **not automatically saved** to the database. Managers remain responsible for reviewing the suggestions and creating the product.

### API Endpoint

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/v1/ai/product-suggestions` | Generate product information suggestions |

**Authorization:** ADMIN and MANAGER

EMPLOYEE users do not have permission to access this endpoint.

### Request

```json
{
  "description": "Wireless keyboard with Bluetooth connectivity and a rechargeable battery"
}
```

**Validation rules:**
- Description is required.
- Description must not be blank.
- Maximum description length: 1000 characters.

### Example Response

```json
{
  "suggestedName": "Wireless Bluetooth Rechargeable Keyboard",
  "suggestedDescription": "A wireless keyboard featuring Bluetooth connectivity and a built-in rechargeable battery for convenient typing.",
  "suggestedCategoryName": "Electronics"
}
```

### How It Works

1. The manager submits a product description.
2. TechSupply retrieves the available active product categories.
3. Spring AI sends the description and category list to Google Gemini.
4. Gemini generates structured product suggestions.
5. TechSupply validates the suggested category against the active categories.
6. The API returns the suggestions for manager review.

### Configuration

Configure the following environment variable:

```properties
GEMINI_API_KEY=your_gemini_api_key
```

The application uses Spring AI's Google GenAI integration to communicate with Gemini.

### Important Design Decisions

- AI suggestions are not persisted automatically.
- SKU generation remains a manager responsibility.
- Product prices and inventory quantities are not generated by AI.
- Suggested categories must match existing active categories.
- AI failures do not prevent managers from using the normal product creation workflow.
- AI provider credentials are supplied through environment variables and must never be committed to source control.

### Error Handling

| HTTP Status | Meaning |
|---|---|
| 200 OK | Product suggestions generated successfully |
| 400 Bad Request | Invalid request or description |
| 401 Unauthorized | Authentication required |
| 403 Forbidden | Insufficient permissions |
| 503 Service Unavailable | AI service temporarily unavailable |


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
| Spring Boot Actuator | Health checks |
| JUnit 5, Mockito, AssertJ | Testing |
| Maven | Build and dependency management |
| Docker | Containerization |
| Render | Hosting |
| TiDB Cloud | Managed MySQL-compatible database (production) |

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
| `/actuator/health/**` | Actuator health and liveness probes (used by the hosting platform) |
| `/swagger-ui/**`, `/v3/api-docs/**` | API documentation |
| `/api/v1/auth/login` | Login |

Everything else requires a valid JWT. Only the health endpoints are exposed under `/actuator`; other actuator endpoints stay disabled or protected.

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


### Dashboard


| Method | Endpoint | Description | Minimum role |
|---|---|---|---|
| GET | `/api/v1/dashboard/overview` | Overview of analytics  | Employee |

---

## Pagination and Sorting

Collection endpoints are paginated using standard Spring Data parameters.

| Parameter | Description | Example |
|---|---|---|
| `page` | Zero-based page index | `page=0` |
| `size` | Number of items per page | `size=20` |
| `sort` | Field and direction, repeatable | `sort=name,asc` |

```bash
curl "https://techsupply-api.onrender.com/api/v1/products?page=0&size=10&sort=name,asc" \
  -H "Authorization: Bearer <your-jwt-token>"
```

Paginated responses have this shape:

```json
{
  "content": [
    { "id": 1, "name": "Mechanical Keyboard" }
  ],
  "pageable": { "pageNumber": 0, "pageSize": 10 },
  "totalElements": 42,
  "totalPages": 5,
  "first": true,
  "last": false
}
```

---

## Error Responses

Errors are returned as JSON with a consistent structure and the appropriate HTTP status code.

```json
{
  "status": 400,
  "message": "quantity must be greater than 0",
  "timestamp": "2026-12-16T10:15:30Z",
}
```

| Status | Meaning |
|---|---|
| `400 Bad Request` | Validation failed or the request body is malformed |
| `401 Unauthorized` | Missing, invalid or expired JWT |
| `403 Forbidden` | Authenticated, but the role is not allowed to do this |
| `404 Not Found` | The requested resource does not exist |

---

## Example: Recording a Stock Movement

Every stock movement updates the inventory and writes an audit record with the previous and new quantity and the user who made the change.

**Request**

```bash
curl -X POST https://techsupply-api.onrender.com/api/v1/stock-movements \
  -H "Authorization: Bearer <your-jwt-token>" \
  -H "Content-Type: application/json" \
  -d '{
    "productId": 1,
    "movementType": "STOCK_OUT",
    "quantity": 5,
    "reason": "Customer order #1042"
  }'
```

**Response** `201 Created`

```json
{
  "id": 42,
  "productId": 1,
  "movementType": "STOCK_OUT",
  "quantity": 5,
  "previousQuantity": 50,
  "newQuantity": 45,
  "reason": "Customer order #1042",
  "performedBy": "demo@techsupply.dev",
  "createdAt": "2026-12-16T10:15:30Z"
}
```

A movement that would push the stock below zero is rejected, because the database also enforces non-negative quantities.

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

`JWT_SECRET` should be a long random string (at least 32 characters) so the signing key is strong enough.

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

A multi-stage Dockerfile is included. The build stage compiles the app with the Maven Wrapper, and the runtime image uses Java 21 and runs as a non-root user.

### Option 1: Docker Compose (app + MySQL, one command)

```bash
docker compose up --build
```

This starts a MySQL 8 container and the API. Flyway creates the schema on first start, and the API is available at `http://localhost:8080`. To set your own secrets, export them first:

```bash
export JWT_SECRET="a-long-random-string-of-at-least-32-characters"
export ADMIN_USERNAME=admin
export ADMIN_EMAIL=admin@example.com
export ADMIN_PASSWORD="replace_with_a_strong_password"
docker compose up --build
```

Stop everything with `docker compose down` (add `-v` to also delete the database volume).

### Option 2: Build and run the image yourself

```bash
docker build -t techsupply:latest .

docker run --rm -p 8080:8080 \
  -e SERVER_PORT=8080 \
  -e DB_URL="jdbc:mysql://host.docker.internal:3306/techsupplydb" \
  -e DB_USERNAME=your_database_username \
  -e DB_PASSWORD=your_database_password \
  -e JWT_SECRET="a-long-random-string-of-at-least-32-characters" \
  techsupply:latest
```

Use this when you already have a MySQL database running on your machine. `host.docker.internal` points the container at the host; on Linux, also add `--add-host=host.docker.internal:host-gateway`. The database must be reachable from inside the container.

---

## Deployment

The live API is deployed as follows.

| Component | Service |
|---|---|
| Application hosting | [Render](https://render.com) web service, built and run from the project's Dockerfile |
| Database | [TiDB Cloud](https://www.pingcap.com/tidb-cloud/) (MySQL-compatible), connected over TLS |
| Continuous deployment | Auto-deploy on every push to the `main` branch |
| Health check path | `/actuator/health/liveness` |

### How a deploy works

1. A push to `main` triggers Render to build the Docker image.
2. Render starts the container with the `prod` Spring profile and the environment variables below.
3. Flyway validates and applies any pending database migrations on startup.
4. Render calls `/actuator/health/liveness`. Once it returns `200`, the new version goes live and the old one is shut down (zero-downtime deploy).

The health check path must be publicly accessible, so `/actuator/health/**` is permitted in the security configuration and the liveness probe is enabled.

### Environment variables on Render

| Variable | Purpose |
|---|---|
| `DB_URL` | JDBC URL of the TiDB Cloud database (`sslMode=VERIFY_IDENTITY`) |
| `DB_USERNAME` / `DB_PASSWORD` | Database credentials |
| `JWT_SECRET` | Secret used to sign JWTs |
| `ADMIN_USERNAME` / `ADMIN_EMAIL` / `ADMIN_PASSWORD` | Seed the first admin account on startup |

### Environments

| Environment | Where it runs | Notes |
|---|---|---|
| Development | Local machine, `./mvnw spring-boot:run` or Docker Compose | Local MySQL, local secrets |
| Testing | `./mvnw clean verify` | Unit tests with JUnit 5, Mockito and AssertJ |
| Production | Render + TiDB Cloud | `prod` profile, secrets stored in Render's environment settings |

### Notes

- Startup takes around 80 seconds on the free tier because of limited CPU, so the first deploy and the first request after idling are slow.
- Secrets are never committed. They are set in the Render dashboard.

---

## Project Status

TechSupply is an actively developed backend portfolio project with a public deployment. The current scope is the core inventory management MVP: authentication, categories, products, pricing, inventory tracking and stock movement history.

### Planned improvements

- Expanded integration testing
- Additional security and authorization testing
- Improved operational monitoring
- Reporting and inventory analytics
- Concurrency control on stock movements (for example, optimistic locking with `@Version` so simultaneous updates to the same stock cannot overwrite each other)
- CI pipeline running `./mvnw verify` on every push

---

## Author and Contact

**ekabotdev**
Backend Developer | Java | Spring Boot | MySQL

[GitHub](https://github.com/ekabotdev) | [LinkedIn](https://www.linkedin.com/in/ekabotdev) |
[Email](mailto:ekabotdev@gmail.com)