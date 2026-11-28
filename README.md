# TechSupply — Inventory Management API

A RESTful inventory management system built with Java and Spring Boot. TechSupply provides product catalog management, category management, pricing, inventory tracking, and stock movement history through a secured REST API.

## Overview

TechSupply is a backend application designed to manage the core inventory operations of a business.

The system provides functionality for managing products and categories, maintaining product price history, tracking available stock, and recording stock movements with user accountability.

It uses JWT-based authentication and role-based authorization to control access to protected API operations.

## Features

- **Authentication:** User registration and login with JWT-based authentication.
- **Role-based authorization:** Access control using ADMIN, MANAGER, EMPLOYEE, and CUSTOMER roles.
- **Category management:** Create, retrieve, update, and deactivate product categories.
- **Product management:** Create, retrieve, update, and deactivate products.
- **Product pricing:** Maintain product prices and retrieve current prices and historical pricing records.
- **Inventory management:** Track stock quantities and reorder levels for products.
- **Stock movement tracking:** Record stock changes, including movement type, quantity, previous quantity, new quantity, reason, and responsible user.
- **Pagination:** Paginated retrieval of supported collection endpoints.
- **API documentation:** Interactive API documentation using OpenAPI and Swagger UI.
- **Database migrations:** Version-controlled database schema management using Flyway.

## API Documentation

TechSupply provides interactive API documentation through Swagger UI.

The documentation allows developers to explore available endpoints,
understand request and response structures, and test API operations.

![TechSupply Swagger UI](docs/images/swagger-ui.png)

## Technology Stack

| Technology | Purpose |
|---|---|
| Java 21 | Programming language |
| Spring Boot 3.5.4 | Backend framework |
| Spring Web | REST API development |
| Spring Data JPA | Database persistence |
| Hibernate | ORM |
| MySQL | Relational database |
| Flyway | Database migrations |
| Spring Security | Application security |
| JWT | Token-based authentication |
| BCrypt | Password hashing |
| Jakarta Validation | Request validation |
| Lombok | Boilerplate reduction |
| Springdoc OpenAPI | API documentation |
| JUnit 5 | Testing |
| Mockito | Mocking |
| AssertJ | Test assertions |
| Maven | Build and dependency management |

## Architecture

TechSupply is implemented as a monolithic Spring Boot application with feature-based package organization.

The application separates business functionality into feature packages, including:

- `category`
- `product`
- `productprice`
- `inventory`
- `stockmovement`
- `user`
- `common`

Each feature contains its relevant application components, such as controllers, services, repositories, entities, and DTOs.

This structure keeps related business functionality together while maintaining a straightforward application architecture.

## Database Design

TechSupply uses MySQL with Flyway-managed schema migrations.

The database contains the following tables:

| Table | Responsibility |
|---|---|
| `users` | Stores user accounts, credentials, and roles |
| `categories` | Stores product categories |
| `products` | Stores product information |
| `product_prices` | Stores product pricing records and price history |
| `inventory` | Stores current stock quantities and reorder levels |
| `stock_movements` | Records inventory changes and the users responsible |

### Entity Relationships

- A category can contain multiple products.
- A product can have multiple price records.
- A product has at most one inventory record.
- An inventory record can have multiple stock movements.
- A user can perform multiple stock movements.

### Database Considerations

- Product prices use `DECIMAL(12,2)` for monetary precision.
- Inventory quantities and reorder levels have database-level non-negative constraints.
- Stock movement quantities must be greater than zero.
- Stock movements reference both inventory records and users.
- Foreign-key constraints maintain referential integrity.
- An index on `product_prices.product_id` supports product price lookups.
- Flyway manages schema changes through versioned migration scripts.
- Hibernate uses `ddl-auto: validate` to validate the entity mappings against the database schema.

## Authentication and Authorization

TechSupply uses Spring Security and JWT for API authentication.

### Authentication Flow

1. A user registers or logs in.
2. The application issues a JWT after successful authentication.
3. The client includes the token in subsequent protected requests.
4. The JWT authentication filter validates the token.
5. The application loads the authenticated user's details and authorities.
6. Spring Security establishes the authentication context.
7. Method-level authorization determines whether the user can perform the requested operation.

Include the token in the request header:

```http
Authorization: Bearer <your-jwt-token>
```

Passwords are hashed using BCrypt.

The application uses stateless session management and method-level authorization through Spring Security.

### Role Permissions

| Operation | ADMIN | MANAGER | EMPLOYEE |
|---|:---:|:---:|:---:|
| Create categories | Yes | Yes | No |
| View categories | Yes | Yes | Yes |
| Update/deactivate categories | Yes | Yes | No |
| Create products | Yes | Yes | No |
| View products | Yes | Yes | Yes |
| Update/deactivate products | Yes | Yes | No |
| Set product prices | Yes | Yes | No |
| View current prices and history | Yes | Yes | Yes |
| View inventory | Yes | Yes | Yes |
| Record stock movements | Yes | Yes | Yes |
| View stock movement history | Yes | Yes | Yes |

The CUSTOMER role is defined in the application, but it does not have access through the feature endpoint authorization rules listed above.

## API Endpoints

All application API endpoints use the `/api/v1` base path.

### Authentication

| Method | Endpoint | Description |
|---|---|---|
| POST | `/auth/register` | Register a user |
| POST | `/auth/login` | Authenticate a user |

### Categories

| Method | Endpoint | Description |
|---|---|---|
| POST | `/categories` | Create a category |
| GET | `/categories` | Retrieve categories |
| GET | `/categories/{id}` | Retrieve a category |
| PUT | `/categories/{id}` | Update a category |
| PATCH | `/categories/{id}/deactivate` | Deactivate a category |

### Products

| Method | Endpoint | Description |
|---|---|---|
| POST | `/products` | Create a product |
| GET | `/products` | Retrieve products |
| GET | `/products/{id}` | Retrieve a product |
| PUT | `/products/{id}` | Update a product |
| PATCH | `/products/{id}/deactivate` | Deactivate a product |

### Product Pricing

| Method | Endpoint | Description |
|---|---|---|
| POST | `/product-prices` | Set a product price |
| GET | `/products/{productId}/price` | Retrieve the current product price |
| GET | `/products/{productId}/price-history` | Retrieve product price history |

### Inventory

| Method | Endpoint | Description |
|---|---|---|
| GET | `/inventory` | Retrieve inventory records |
| GET | `/inventory/{productId}` | Retrieve inventory for a product |

### Stock Movements

| Method | Endpoint | Description |
|---|---|---|
| POST | `/stock-movements` | Record a stock movement |
| GET | `/stock-movements` | Retrieve stock movement history |
| GET | `/stock-movements/{movementId}` | Retrieve a stock movement |
| GET | `/products/{productId}/stock-movements` | Retrieve stock movements for a product |

## Getting Started

### Prerequisites

Ensure you have the following installed:

- Java 21
- MySQL
- Git

Maven does not need to be installed separately because the project includes the Maven Wrapper.

### 1. Clone the repository

```bash
git clone <YOUR_GITHUB_REPOSITORY_URL>
cd techsupply-inventory-management-api
```

### 2. Create the database

Create a MySQL database:

```sql
CREATE DATABASE techsupplydb;
```

### 3. Configure environment variables

The application requires the following environment variables:

```env
DB_USERNAME=your_database_username
DB_PASSWORD=your_database_password
JWT_SECRET=your_secure_jwt_secret
```

You can use the provided `.env.example` as a reference.

Configure these variables in your operating system, terminal, or IDE run configuration before starting the application.

Do not commit actual credentials or secrets to version control.

### 4. Run the application

On Linux or macOS:

```bash
./mvnw spring-boot:run
```

On Windows:

```bash
mvnw.cmd spring-boot:run
```

Flyway applies the database migrations when the application starts.

The API runs on:

```text
http://localhost:8080
```

## API Documentation

Once the application is running, access the interactive Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

OpenAPI specification:

```text
http://localhost:8080/v3/api-docs
```

## Running Tests

Execute the complete Maven verification lifecycle:

```bash
./mvnw clean verify
```

On Windows:

```bash
mvnw.cmd clean verify
```

The project includes unit tests covering category, product, product pricing, inventory, and stock movement functionality.

## Project Status

TechSupply is an actively developed backend portfolio project.

The current implementation focuses on the core inventory management MVP, including authentication, product and category management, pricing, inventory tracking, and stock movement history.

## Future Improvements

Potential areas for future development include:

- Expanded integration testing.
- Additional security and authorization testing.
- Improved operational monitoring.
- Further reporting and inventory analytics.

## Author

**ekabotdev**

Backend Developer | Java | Spring Boot | MySQL

GitHub: https://github.com/ekabotdev