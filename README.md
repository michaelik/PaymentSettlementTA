# Payment Settlement Service

A REST API for the basic flow of a payment processor. Merchants create transactions, each
transaction is charged a processing fee, and successful transactions that haven't been paid
out yet can be batched into a settlement for the merchant.

Stack: Kotlin on Spring Boot 3.5, PostgreSQL through `JdbcTemplate`, Basic Auth, and an
OpenAPI/Swagger UI for the docs.

## Setup

You'll need JDK 17 and a running PostgreSQL (13 or newer). Gradle itself isn't required;
the wrapper (`./gradlew`) already pins version 8.14.5.

First create the database:

```bash
createdb payments_db
```

The schema in `src/main/resources/schema.sql` runs automatically on startup
(`spring.sql.init.mode=always`) and uses `CREATE TABLE IF NOT EXISTS`, so there's no
separate migration step and starting twice is harmless. It also turns on the `pgcrypto`
extension so Postgres can generate UUIDs.

Connection details and credentials have local defaults in `application.yaml` and can be
overridden with environment variables. Copy `.env.example` to `.env` and fill in the values:

```bash
cp .env.example .env
```

Spring Boot doesn't read `.env` on its own, so either source it before running
(`set -a; source .env; set +a`) or set the same variables in your IDE run configuration.
See `.env.example` for the full list.

Then run it:

```bash
./gradlew bootRun     # starts on http://localhost:8080
./gradlew test        # run the tests
```
# How to Access Swagger UI

Once the application is running, open your browser and navigate to:
```
http://localhost:8080/swagger-ui.html
```

The swagger endpoints are public;
everything else needs Basic Auth. Quick smoke test:

```bash
curl -u admin:password -X POST http://localhost:8080/api/v1/merchants \
  -H 'Content-Type: application/json' \
  -d '{"businessName":"Acme Ltd","email":"ops@acme.com","settlementAccount":"0123456789"}'
```

## Architecture & Decisions

Endpoints by domain:

| Domain           | Endpoints                                                                                                |
|------------------|----------------------------------------------------------------------------------------------------------|
| **Merchants**    | `POST /api/v1/merchants`, `GET /api/v1/merchants/{id}`                                                   |
| **Transactions** | `POST /api/v1/transactions`, `GET /api/v1/transactions` (filter + page), `GET /api/v1/transactions/{id}` |
| **Settlements**  | `POST /api/v1/settlements`, `GET /api/v1/settlements?merchantId=`, `GET /api/v1/settlements/{batchId}`   |

The brief didn't ask for a specific framework, so I went with Kotlin on Spring Boot. It
hands you the web layer, DI, validation, security and DB wiring for free, which left me
free to spend the time on the actual payment and settlement logic.

For data access I used `JdbcTemplate` instead of JPA. The queries are simple enough that
plain SQL is clearer than an ORM, and it avoids lazy-loading and N+1 surprises.

Money is `BigDecimal` everywhere and `NUMERIC(15,2)` in the DB, so there's no floating point
involved. The fee is 1.5% of the amount capped at 200.00, rounded half-up to two places (see
`FeeCalculator`). The settlement amount (`amount - fee`) is worked out and stored when the
transaction is created, so a later payout never has to recompute the fee.

Settling is the part most worth getting right, so it's a single `@Transactional` method. It
pulls every unsettled `SUCCESS` transaction for the merchant, creates one batch with the
totals, and links the transactions to it with a single `UPDATE ... WHERE id = ANY(...)`. It
then checks the number of rows actually updated against what it expected. If something else
settled some of those rows first the counts won't match, so it throws and the whole thing
rolls back rather than writing a half-finished batch.

A few smaller things:

- `(merchant_id, merchant_ref)` is unique so a merchant can't record the same transaction
  twice, and merchant email is unique too. Both are checked up front for a clean 409, with
  the DB constraint as a backstop if two identical requests race.
- Every response, success or error, comes back in the same `ResponseBody` envelope
  (`success`, `message`, `data`, `timestamp`) via `BaseResponse`.
- `GlobalExceptionHandler` maps the domain exceptions to status codes: 404 for not found,
  409 for duplicates, 422 for a suspended merchant or nothing to settle, 400 for validation.
  Anything unexpected is logged and returned as a generic 500 so internals don't leak.
- Security is Basic Auth with one in-memory user and stateless sessions. CSRF is off because
  there are no cookies or sessions to protect.

## Assumptions

- Transactions take an ISO-4217 currency code but default to `NGN`. The 200.00 fee cap is a
  flat number and isn't currency-aware; a real system would set caps per currency.
- The customer debit is faked. `TransactionService.simulateDebit` always returns `SUCCESS`,
  so there's no real bank or PSP call and nothing ever ends up `FAILED`. The status enum
  (`INITIATED`/`SUCCESS`/`FAILED`) leaves room to wire that in later.
- Settlement is manual and per-merchant. You call `POST /settlements` for one merchant;
  nothing runs it on a schedule. It groups and marks the transactions and logs the payout,
  but doesn't actually move money to a bank.
- When you do settle, every available `SUCCESS` transaction goes in. There's no minimum
  amount, payout window, or rolling reserve.
- There's one API client. A single shared Basic Auth credential stands in for a trusted
  internal caller, so there's no per-merchant login or API keys, and the security role label
  is cosmetic since only authentication is enforced, not roles.
- It assumes trusted, low-volume use: no rate limiting, idempotency keys, or audit log
  beyond timestamps and the application logs.
- Filtering is lenient. The `status` filter goes straight into the query, so an unknown
  value just matches nothing instead of erroring, and the date filters use the server's
  local time zone.
