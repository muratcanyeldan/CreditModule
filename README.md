# CreditModule

CreditModule is a Spring Boot microservice that manages customers, loans, loan installments, and system parameters for a
credit platform.

Technologies & patterns: Spring Boot 3.5.7, Java 25, Spring Data JPA/Hibernate, Flyway migrations, Redis (Lettuce)
cache, Jakarta Validation with custom constraints, layered packages (`entity`, `dto`, `repository`,
`service`, `controller`, `validator`, `exception`, `mapper`), Docker/Docker Compose, and Testcontainers.

---

## Setup Instructions

### Prerequisites

- Docker & Docker Compose

### Clone & build

```bash
git clone https://github.com/muratcanyeldan/CreditModule.git
cd CreditModule
docker compose up -d --build
```

### Application configuration

Flyway executes automatically at startup (`spring.flyway.enabled=true`) and migrates schema `credit`.
Flyway will create schema `credit` and seed parameters automatically on first start.

You can access Swagger UI at `http://localhost:9040/api/swagger-ui/swagger-ui/index.html`

---

## Authentication & Authorization

### Default admin user

| Username | Password | Role  |
|----------|----------|-------|
| `admin`  | `admin`  | ADMIN |

### Obtaining a token

```http
POST /v1/customer/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin"
}
```

The endpoint returns:

```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}
```

Pass the token on subsequent requests with `Authorization: Bearer <token>`.

### Creating customers

- `POST /v1/customer/register` — Create new `ADMIN` or `CUSTOMER` customer. Only call this endpoint after authenticating
  as
  an administrator.

### Access rules

- `ADMIN` can call every endpoint.
- `CUSTOMER` users can create/list/pay loans only for their own `customerId`. Attempts to access other customers’ data
  return `403 Forbidden`.
- Parameter endpoints (`/v1/parameter/**`) are admin-only.

---

## Business Rules

1. **Whole-installment payments**: Installments are either fully settled or untouched. If the provided payment cannot
   cover the entire adjusted amount (base ± discount/penalty), processing stops.
2. **3-month eligibility**: Only installments with due dates on or before the 1st day three calendar months ahead of the
   payment date are payable.
3. **Bonus/Penalty**:
    - Early payment discount  
      `discount = amount * 0.001 * daysEarly`, rounded to 2 decimals using `HALF_DOWN`.
    - Late payment penalty  
      `penalty = amount * 0.001 * daysLate`, rounded with `HALF_UP`.
4. **Credit limit management**:
    - Loan creation increases the customer’s `usedCreditLimit` by the principal amount.
    - Each paid installment reduces the customer’s used limit by the original installment amount (before adjusting for
      discount/penalty), preventing negative balances.

---

## Validation & Parameters

- `@ValidInterestRate` queries `ParameterService` for `INTEREST_RATE_MIN`/`MAX`. Results are cached in Redis. If values
  are updated via `/v1/parameter`, `@CacheEvict` ensures subsequent validations observe
  the new range.
- `@ValidInstallmentCount` uses the `VALID_INSTALLMENT_COUNTS` parameter to validate acceptable installment options.
  Fallback defaults apply if the parameter is unavailable.
- Validators rely on `ParameterServiceImpl` which uses Redis-backed caching to minimize DB reads while remaining
  consistent after updates.

---

## Testing

### Running tests

```bash
mvn test
```

---

## Endpoints

Example postman collection created in 'postman-collection' folder.
