# MinisShop Backend

Spring Boot backend for an online miniature store with JWT auth, PostgreSQL persistence, Stripe checkout, and Cloudinary image hosting.

## Tech Stack

- Java 21
- Spring Boot 3.4.4
- Spring Security + JWT (cookie-based auth token)
- Spring Data JPA + PostgreSQL
- Stripe (`stripe-java`)
- Cloudinary (`cloudinary-http5`)
- Maven

## Features

- User registration, login, logout
- Role-based access (`USER`, `ADMIN`)
- Shop items and gallery items APIs
- Admin CRUD for products/gallery and commission workflows
- Stripe checkout for cart and commissions
- Stripe webhook handling (`checkout.session.completed`)

## Requirements

- JDK 21+
- Maven 3.9+ (or Maven Wrapper)
- PostgreSQL database
- Stripe account + webhook endpoint
- Cloudinary account

## Configuration

This project uses environment variables (via `spring-dotenv` + Spring placeholders).

Create a `.env` file in the project root:

```toml
# App
PORT=8080
FRONTEND_URL='http://localhost:3000'

# Database
POSTGRES_HOST="db"
POSTGRES_DB="minis_shop"
POSTGRES_URL="jdbc:postgresql://db:5432/minis_shop"
POSTGRES_USERNAME='postgres'
POSTGRES_PASSWORD='postgres'

# JWT
SECRET_SHA='replace-with-long-random-secret'

# Stripe
STRIPE_SECRET='sk_test_xxx'
STRIPE_WEBHOOK_SECRET='whsec_xxx'

# Cloudinary
CLOUD_NAME='your-cloud'
API_KEY='your-key'
API_SECRET='your-secret'
```

## Run Locally

1. Build and run:

```bash
./mvnw spring-boot:run
```

On Windows PowerShell:

```powershell
.\mvnw.cmd spring-boot:run
```

2. API starts on `http://localhost:8080` (or `PORT`).

## Build Jar

```bash
./mvnw clean package
java -jar target/minis-shop.jar
```

## Docker

The Dockerfile expects `target/minis-shop.jar` to already exist.

1. Build jar first:

```bash
./mvnw clean package
```

2. Build image:

```bash
docker build -t minis-shop .
```

3. Run container with env vars:

```bash
docker run --env-file .env -p 8080:8080 minis-shop
```

## API Overview

Base routes:

- `/api/auth` authentication
- `/api/shop` public/user shop operations
- `/api/admin` admin-only operations
- `/api/stripe/webhook` Stripe callback endpoints

### Auth (`/api/auth`)

- `POST /register` body: `{ "username", "email", "password" }`
- `POST /login` body: `{ "username", "password" }`
- `POST /logout`
- `GET /role`

`/login` sets an HTTP-only cookie named `MINIS_JWT`.

### Shop (`/api/shop`)

- `GET /items`
- `GET /{id}`
- `GET /gallery/items`
- `GET /safeMe` (authenticated)
- `GET /username` (authenticated)
- `POST /checkout` body: `[{ "postId", "quantity" }]` (authenticated)
- `POST /checkout-commission` body: `{ "commissionId" }` (authenticated)

### Admin (`/api/admin`, authority `ADMIN`)

Selected endpoints:

- `GET /all`, `GET /post/{id}`
- `POST /create`, `PUT /update`, `DELETE /delete/{id}`
- `GET /gallery/all`, `GET /gallery/post/{id}`
- `POST /gallery/create`, `PUT /gallery/update`, `DELETE /gallery/delete/{id}`
- `POST /commission/init`
- `PUT /commission/update`
- `GET /commissions/all`, `GET /commission/{id}`
- `GET /users/transactions`

### Stripe Webhook

- `POST /api/stripe/webhook/completed`
- Requires `Stripe-Signature` header and `STRIPE_WEBHOOK_SECRET`.

## Testing

```bash
./mvnw test
```

## Notes

- Do not commit real secrets.
- `spring.jpa.hibernate.ddl-auto=update` is currently enabled; use stricter migration strategy for production.
- CORS allowed origin is controlled by `FRONTEND_URL`.