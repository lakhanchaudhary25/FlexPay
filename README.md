# FlexPay

FlexPay is a learning project: a Spring Boot REST API for user accounts and a digital wallet. I’m building it to practice backend fundamentals and progressively add the reliability patterns used in transactional systems. It is a demo, not a real-money or production-ready financial service.

## What’s implemented

- User registration with request validation and BCrypt password hashing.
- Wallet creation, balance checks, deposits, withdrawals, and peer-to-peer transfers.
- Transaction records for wallet activity and an endpoint for transaction history.
- A layered structure with controllers, services, repositories, entities, DTOs, and mappers.
- Centralized API error handling and role-based authorization scaffolding.
- JWT authentication work is underway; access-token login and the refresh-token lifecycle are not complete or verified yet.

Wallet operations use database transactions, but concurrent balance updates are not protected yet. Do not treat transfers as safe for concurrent or real-world financial use.

## Tech stack

- Java 21
- Spring Boot 4.1.0
- Spring MVC, Spring Security, Spring Data JPA, and Hibernate
- MySQL
- Maven
- JJWT

## API overview

| Method | Endpoint | Purpose |
| --- | --- | --- |
| `POST` | `/auth/users` | Register a user |
| `POST` | `/auth/tokens` | Login (token work in progress) |
| `GET` | `/users` | Get the authenticated user's profile |
| `PUT` | `/users/passwords` | Change the authenticated user's password |
| `GET` | `/wallets/balance` | Check the authenticated user's balance |
| `POST` | `/wallets/deposits` | Deposit into the authenticated user's wallet |
| `POST` | `/wallets/withdrawals` | Withdraw from the authenticated user's wallet |
| `POST` | `/transactions` | Transfer funds to another user |
| `GET` | `/wallets/transactions` | Get the authenticated user's transaction history |

Except for registration and login, endpoints require authentication. The API and authentication flow are still evolving.

## Run locally

1. Install Java 21 and have a local MySQL server available.
2. Create the `wallet_db` database.
3. Configure the datasource credentials in `src/main/resources/application.properties`. Keep real credentials out of Git.
4. Set `JWT_SECRET` to a Base64-encoded signing key in your environment.
5. Start the app:

   ```bash
   ./mvnw spring-boot:run
   ```

The current Hibernate configuration updates the schema automatically for local development. Database migrations are a planned improvement; do not use this schema setup for production.

## Roadmap

1. Finish access-token and refresh-token issuance, rotation, and revocation; then add tests for the auth lifecycle.
2. Add idempotency to money-moving requests so retries cannot apply the same operation twice.
3. Protect wallet updates against concurrent transfers and withdrawals; test competing operations and balance invariants.
4. Add pagination and stable ordering to transaction history.
5. Add an email outbox so email delivery can be retried without coupling it to the main database transaction.
6. Add database migrations and broader automated tests for wallet operations, authorization, and error responses.

## Project status

This project is actively being developed as a Spring Boot learning exercise. The authentication changes currently in progress are unfinished, and automated coverage is minimal. Features and roadmap items should be considered learning milestones, not claims of production readiness.
