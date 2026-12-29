# FlexPay

FlexPay is a learning project: a Spring Boot REST API for user accounts and a digital wallet. It is a hands-on way to practice authentication, relational data modeling, transaction handling, and backend reliability patterns. It is a demo application, not a real-money or production-ready financial service.

## Features

- User registration with request validation, BCrypt password hashing, and automatic wallet creation.
- Wallet balance checks, deposits, withdrawals, and peer-to-peer transfers.
- Transaction records for wallet activity and a transaction-history endpoint.
- Layered application structure with controllers, services, repositories, entities, request/response DTOs, and mappers.
- Centralized API error responses and role-based authorization for admin routes.
- JWT access-token authentication and a refresh-token flow.

### Authentication and token lifecycle

- Login issues a short-lived signed JWT access token and a longer-lived opaque refresh token.
- Protected routes accept the access token in the `Authorization: Bearer <access-token>` header.
- Refresh tokens are stored in the database as SHA-256 hashes, not as raw token values.
- Refreshing rotates the token: the old token is revoked and a replacement refresh token and access token are returned.
- Refresh-token families are tracked. Reuse of a revoked refresh token triggers revocation of active tokens in that family.
- Refresh-token validation also checks expiration and whether the account is active.
- Logging out all devices and changing a password increment the user's token version and revoke all active refresh tokens for that account.

Access tokens are configured for 15 minutes and refresh tokens for 7 days in `application.properties`. Keep signing keys and database credentials outside source control, and store issued tokens securely on the client. The current API returns both tokens in JSON; if the refresh token is moved to an automatically attached cookie, add CSRF protection before relying on that cookie.

After login, send the access token on protected requests:

```http
Authorization: Bearer <access-token>
```

When it expires, send the refresh token to `POST /auth/refresh`:

```json
{
  "refreshToken": "<refresh-token>"
}
```

The response contains the new access token and rotated refresh token. A refresh token is single-use; clients should replace the old token after a successful refresh.

## API overview

| Method | Endpoint | Purpose | Access |
| --- | --- | --- | --- |
| `POST` | `/auth/users` | Register a user | Public |
| `POST` | `/auth/tokens` | Log in and issue tokens | Public |
| `POST` | `/auth/refresh` | Rotate refresh token and issue new tokens | Public |
| `POST` | `/auth/logout-all-devices` | Invalidate access tokens and revoke refresh tokens for the user | Bearer token |
| `GET` | `/users` | Get the authenticated user's profile | Bearer token |
| `PUT` | `/users/passwords` | Change the authenticated user's password | Bearer token |
| `GET` | `/wallets/balance` | Check the authenticated user's balance | Bearer token |
| `POST` | `/wallets/deposits` | Deposit funds | Bearer token |
| `POST` | `/wallets/withdrawals` | Withdraw funds | Bearer token |
| `GET` | `/wallets/transactions` | Get transaction history | Bearer token |
| `POST` | `/transactions` | Transfer funds to another user | Bearer token |
| `GET` | `/transactions/Details` | Transaction detail lookup (under refinement) | Bearer token |
| `GET` | `/admin` | Check admin access | Admin role |

Successful registration and money-moving requests return `201 Created`. Reads, login, refresh, logout, and password-change requests return `200 OK`.

## Technology

- Java 21
- Spring Boot 4.1.0
- Spring MVC, Spring Security, Spring Data JPA, and Hibernate
- MySQL
- Maven
- JJWT

## Run locally

1. Install Java 21 and start a local MySQL server.
2. Create the `wallet_db` database.
3. Set `DB_USERNAME` and `DB_PASSWORD` in your environment; optionally set `DB_URL` to override the local default.
4. Set `JWT_SECRET` to a Base64-encoded signing key of at least 256 bits. For a fresh local schema only, set `DDL_AUTO=update`; the default is `validate`.
5. Start the application:

   ```bash
   ./mvnw spring-boot:run
   ```

Run the test suite with:

```bash
./mvnw test
```

Hibernate validates the schema by default and SQL statement logging is off by default. Database migrations are planned; `DDL_AUTO=update` is for local development only, and this setup is not intended for production.

## Current limitations

- Automated test coverage is still minimal; token and wallet behavior need focused tests.
- Transfers lock both wallet rows in ascending user-ID order and reject inactive wallets. Deposits and withdrawals do not yet use wallet locks, so concurrent operations across those flows still need protection and testing.
- The transfer endpoint requires an `Idempotency-Key` header, but deduplication is not implemented yet; retries can still create duplicate transfers.
- Transaction-history pagination is not implemented.
- The transaction-detail lookup needs correction: it currently uses the wallet ID to query a transaction record.
- Login and refresh endpoints do not yet have rate limiting or account lockout protections; add and test those before exposing the service publicly.

Do not use FlexPay to handle real funds or as a production financial service.

## Roadmap

1. Learn JUnit 5 and Mockito, then add unit and integration tests for the existing authentication and wallet flows.
2. Extend concurrency protection to deposits and withdrawals; test competing operations and balance invariants across all wallet flows.
3. Add idempotency to money-moving requests so retries cannot apply the same operation twice.
4. Add stable, paginated transaction history.
5. Add an email outbox so email delivery can be retried without coupling it to the main database transaction.
6. Add database migrations and broader tests for authorization, validation, and error responses.
