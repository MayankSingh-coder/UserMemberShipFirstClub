# FirstClub Membership Program

In-memory Spring Boot backend for a tiered subscription membership program.

## Architecture

```text
API Controllers
  -> Application Services
    -> In-memory Repositories
      -> Domain Models
```

Packages:

```text
controller   REST controllers
dto          Request and response contracts
model        Plans, tiers, benefits, subscriptions, user activity
service      Business workflows and tier evaluation
repository   In-memory repository abstractions
config       Seeded plans and configurable tier rules
exception    Exceptions and API errors
```

Controllers use request and response DTOs. Domain models are not exposed as HTTP contracts,
so internal entity changes do not force API changes.

## Domain Design

Membership plans are duration and price focused:

- `MONTHLY`
- `QUARTERLY`
- `YEARLY`

Membership tiers are benefit and criteria focused:

- `SILVER`
- `GOLD`
- `PLATINUM`

Tier criteria are configurable with:

- minimum monthly order count
- minimum monthly order value
- eligible cohorts
- `ALL` or `ANY` matching mode

This keeps plan duration independent from tier benefits.

## Concurrency

Subscription mutations use fixed-size striped `ReentrantLock` instances in `SubscriptionService`.
Requests for the same user always use the same lock, preventing concurrent subscribe, upgrade,
downgrade, and cancel requests from corrupting membership state. The fixed stripe count avoids
an unbounded lock map as new users appear.

Mutable subscription and activity aggregates synchronize access to their fields. Tier evaluation
and API response mapping take atomic snapshots while holding the aggregate monitor. In-memory
repositories use `ConcurrentHashMap`.

The concurrency test suite covers:

- 100 simultaneous subscription attempts for one user, repeated 10 times
- 1,000 simultaneous order updates without lost writes
- concurrent order updates and tier evaluations
- 200 competing cancel and plan-change requests, repeated 10 times

For a database-backed production version, replace in-process locks with transactions and optimistic
locking using a version column. Distributed instances cannot coordinate through JVM locks.

## Run

```bash
./gradlew bootRun
```

## Test

```bash
./gradlew test
```

## APIs

Get plans:

```http
GET /api/membership/plans
```

Get tiers:

```http
GET /api/membership/tiers
```

Record order activity:

```http
POST /api/users/u1/orders
Content-Type: application/json

{
  "amount": 1200
}
```

Add user to cohort:

```http
POST /api/users/u1/cohorts
Content-Type: application/json

{
  "cohort": "VIP"
}
```

Check eligible tier:

```http
GET /api/users/u1/membership/eligible-tier
```

Subscribe:

```http
POST /api/users/u1/membership/subscription
Content-Type: application/json

{
  "planCode": "MONTHLY",
  "tierCode": "SILVER"
}
```

Change plan:

```http
PUT /api/users/u1/membership/subscription/plan
Content-Type: application/json

{
  "planCode": "YEARLY"
}
```

Change tier:

```http
PUT /api/users/u1/membership/subscription/tier
Content-Type: application/json

{
  "tierCode": "GOLD"
}
```

Explicit upgrade and downgrade workflows:

```http
PUT /api/users/u1/membership/subscription/tier/upgrade
PUT /api/users/u1/membership/subscription/tier/downgrade
```

Configure plans and tiers at runtime:

```http
POST /api/admin/membership/plans
POST /api/admin/membership/tiers
```

Cancel:

```http
DELETE /api/users/u1/membership/subscription
```

Get current subscription:

```http
GET /api/users/u1/membership/subscription
```

## Demo Flow

1. `GET /api/membership/plans`
2. `GET /api/membership/tiers`
3. Subscribe user to `MONTHLY + SILVER`
4. Record 5 orders for the user
5. `GET /api/users/{userId}/membership/eligible-tier` returns `GOLD`
6. Upgrade tier to `GOLD`
7. Add user to `VIP` cohort
8. Eligible tier becomes `PLATINUM`
