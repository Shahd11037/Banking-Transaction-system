<div align="center">
  
# 🏦 Breakpoint Bank — Implementation
# Banking System (Java 17 + SQL Server JDBC + Spring Boot 3)

A production-quality Banking System featuring a shared plain-Java domain/service/DAO core, raw JDBC persistence on Microsoft SQL Server, an interactive Console CLI, a REST API with Swagger UI, a Bootstrap + Chart.js web dashboard, automated unit/integration/MockMvc/Selenium tests, and Docker support.

</div>

## 🚀 Live Demo

The application is deployed on Railway:

👉 [Breakpoint Bank - Sign In](https://break-point-bank-production.up.railway.app/)

> **Note:** If your browser shows a "Dangerous site" warning, it is a false positive caused by the shared `up.railway.app` domain. You can safely continue.
---

## Features

- **Account Management (OOP & Patterns)**:
  - `SavingsAccount` with 3% annual interest compounded monthly (`SavingsInterestStrategy`) and zero overdraft.
  - `CheckingAccount` with a `1000.00` default overdraft limit and excess-withdrawal monthly fees beyond 5 free withdrawals (`CheckingFeeStrategy`).
  - All monetary math uses `BigDecimal` with scale `2` and `RoundingMode.HALF_UP`.
- **Atomic Transfers & Concurrency**:
  - Atomic JDBC transactions (`setAutoCommit(false)`, `commit()`, `rollback()`).
  - Deadlock-free per-account `ReentrantLock` ordering + SQL Server `WITH (UPDLOCK, ROWLOCK)` row locks.
  - Configurable daily withdrawal + transfer-out limit (`5000.00` default).
- **Security & Compliance**:
  - BCrypt password hashing (`jBCrypt`), 3-attempt account lockout, admin unlock.
  - Role-based access control (`ADMIN`, `CUSTOMER`) with account ownership checks.
  - Bearer UUID token filter (`OncePerRequestFilter`) for REST endpoints.
  - `AuditService` logging all sensitive/failed operations to `audit_log` and SLF4J/Logback.
  - `FraudDetectionService` flagging transactions `> 5x` account average, `> 5` operations/minute, or above threshold (`10000.00` default) as `SUSPICIOUS` at `WARN` level.
- **Reporting & Exports**:
  - CSV, formatted TXT table, and OpenPDF account statement generation (`exports/`).
- **Dual Delivery**:
  - Interactive console UI (`--console`) and Spring Boot REST API + static Web Dashboard sharing the exact same `BankService`.

---

## Architecture

```mermaid
flowchart LR
    CLI[ConsoleMenu / Main] --> BS[BankService]
    CLI --> AS[AuthService]
    CLI --> ES[ExportService]
    UI[Web UI login/dashboard] --> REST[Spring Boot Controllers]
    REST --> TF[TokenAuthFilter]
    REST --> GEH[GlobalExceptionHandler]
    REST --> BS
    REST --> AS
    REST --> ES
    BS --> FDS[FraudDetectionService]
    BS --> AUD[AuditService]
    BS --> DAO[Raw JDBC DAOs]
    AS --> DAO
    AUD --> DAO
    DAO --> DB[(Microsoft SQL Server - BankDB)]
```

**Architecture Rule**: `model`, `factory`, `strategy`, `exception`, `dao`, `service`, `security`, `ui`, and `util` contain **zero Spring dependencies**. Spring Boot is used strictly for REST controllers, validation, Swagger, static UI hosting, and bean wiring in `BeanConfig`.

---

## Package Structure

```text
bank-system/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── sql/schema.sql
├── docs/
│   ├── class-diagram.puml
│   ├── sequence-transfer.puml
│   └── erd.md
├── postman/BankSystem.postman_collection.json
└── src/
    ├── main/java/com/bank/
    │   ├── BankApplication.java
    │   ├── Main.java
    │   ├── config/          (BeanConfig, TokenAuthFilter)
    │   ├── controller/      (AuthController, AccountController, TransactionController, AdminController, GlobalExceptionHandler)
    │   ├── dao/             (DBConnection, CustomerDAO, AccountDAO, TransactionDAO, UserDAO, AuditLogDAO)
    │   ├── dto/             (CreateAccountRequest, AmountRequest, TransferRequest, LoginRequest, AccountResponse, ErrorResponse)
    │   ├── exception/       (BankException and 6 domain/security subclasses)
    │   ├── factory/         (AccountFactory)
    │   ├── model/           (Customer, Account, SavingsAccount, CheckingAccount, Transaction, User, AuditLog, enums)
    │   ├── security/        (PasswordUtil)
    │   ├── service/         (BankService, AuthService, AuditService, FraudDetectionService, ExportService)
    │   ├── strategy/        (FeeInterestStrategy, SavingsInterestStrategy, CheckingFeeStrategy)
    │   ├── ui/              (ConsoleMenu)
    │   └── util/            (AccountNumberGenerator, ValidationUtil)
    └── test/java/com/bank/...
```

---

## Design Patterns Used

| Pattern | Implementation | Purpose |
| :--- | :--- | :--- |
| **Singleton** | `com.bank.dao.DBConnection` | Centralizes JDBC config loading, schema initialization, and default admin seeding. |
| **Factory** | `com.bank.factory.AccountFactory` | Encapsulates instantiation of `SavingsAccount` and `CheckingAccount` with default strategies. |
| **Strategy** | `com.bank.strategy.FeeInterestStrategy` (`SavingsInterestStrategy`, `CheckingFeeStrategy`) | Decouples monthly interest and excess-withdrawal fee rules from `Account`. |
| **DAO (Data Access Object)** | `com.bank.dao.*DAO` | Isolates parameterized `PreparedStatement` SQL queries and supports transactional `Connection` passing. |
| **Page Object Model (POM)** | `com.bank.selenium.pages.*` | Encapsulates WebDriver locators and actions for maintainable Selenium UI tests. |

---

## Prerequisites (Local SQL Server)

1. **Java 17** and **Maven 3.9+**.
2. **Microsoft SQL Server** running locally:
   - Create database `BankDB` in SQL Server Management Studio (or run `sql/schema.sql`).
   - Enable **TCP/IP** in *SQL Server Configuration Manager* (port `1433`) and enable **SQL Server and Windows Authentication mode** (Mixed Mode) if using `sa`.
   - Copy `.env.example` to `.env` and set `DB_PASSWORD` (never commit `.env`).

---

## How to Run

### 1. Spring Boot Web Server + REST API + Web UI (Default)
```bash
export DB_PASSWORD="YourStrong@Passw0rd"   # PowerShell: $env:DB_PASSWORD="YourStrong@Passw0rd"
mvn spring-boot:run
# Or from packaged JAR:
mvn -DskipTests package
java -jar target/bank-system-1.0.0.jar
```
- **Web Dashboard**: http://localhost:8080/login.html
- **Swagger UI**: http://localhost:8080/swagger-ui.html

### 2. Console Application (`--console`)
```bash
java -jar target/bank-system-1.0.0.jar --console
```

### 3. Docker Compose (App + SQL Server 2022)
```bash
cp .env.example .env
docker compose up --build
```
Docker Compose starts SQL Server 2022, waits for health, creates `BankDB` automatically if missing, mounts `./exports`, and launches the app on port `8080`.

---

## Default Admin Credentials

- **Username**: `admin`
- **Password**: `Admin@123` (seeded with BCrypt hash on first database initialization if not present)

---

## REST API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new `CUSTOMER` user |
| `POST` | `/api/auth/login` | Public | Authenticate and receive Bearer UUID token |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate active Bearer token |
| `POST` | `/api/accounts` | Authenticated | Open a new `SAVINGS` or `CHECKING` account |
| `GET` | `/api/accounts` | Authenticated | List own accounts (all accounts for `ADMIN`) |
| `GET` | `/api/accounts/{number}` | Owner / Admin | Get account details |
| `POST` | `/api/accounts/{number}/deposit` | Owner / Admin | Deposit positive amount |
| `POST` | `/api/accounts/{number}/withdraw` | Owner / Admin | Withdraw positive amount (enforces balance/overdraft/daily limit) |
| `POST` | `/api/transfer` | Owner / Admin | Atomic transfer between two accounts |
| `GET` | `/api/accounts/{number}/history` | Owner / Admin | Filtered history (`from`, `to`, `type`, `min`, `max`) |
| `GET` | `/api/accounts/{number}/statement.pdf` | Owner / Admin | Download PDF statement via OpenPDF |
| `GET` | `/api/accounts/{number}/stats` | Owner / Admin | Totals & last-6-months summary for Chart.js |
| `GET` | `/api/admin/audit-log` | `ADMIN` only | View security & fraud audit log |
| `POST` | `/api/admin/users/{username}/unlock` | `ADMIN` only | Unlock a locked user account |
| `POST` | `/api/admin/interest` | `ADMIN` only | Run monthly interest & fee batch across all accounts |

---

## Running Tests

- **Unit + MockMvc + JaCoCo Verification** (minimum 70% line coverage enforced):
  ```bash
  mvn clean verify
  ```
  JaCoCo report is generated at `target/site/jacoco/index.html`.
- **SQL Server Integration Tests (`BankDB_Test`)**:
  `AccountDAOTest` connects to `BankDB_Test` (creating it automatically). Set `REQUIRE_SQLSERVER=true` in CI to enforce execution against a live SQL Server TCP/IP instance.
- **Selenium Headless Chrome UI Tests**:
  ```bash
  mvn test -Pselenium
  ```

---

## Postman Instructions

1. Import `postman/BankSystem.postman_collection.json` into Postman.
2. Adjust collection variable `baseUrl` if needed (default `http://localhost:8080`).
3. Run requests in order (or use Postman Collection Runner): `2. Login Customer` automatically captures `{{token}}`, and account creation requests capture `{{accountNumber}}` and `{{secondAccountNumber}}`.

---

## Screenshots

- *Login Screen (`login.html`)*: `[Add screenshot here]`
- *Customer Dashboard & Chart.js (`dashboard.html`)*: `[Add screenshot here]`
- *Swagger UI (`/swagger-ui.html`)*: `[Add screenshot here]`

---

## Assumptions

1. **In-Memory Bearer Tokens**: `AuthService` stores bearer UUID tokens in an in-memory `ConcurrentHashMap` with a 60-minute TTL (no Spring Security/JWT). Active REST tokens reset when the server restarts.
2. **Transfer Ledger Representation**: An atomic transfer inserts two records into `transactions`: a `TRANSFER` debit row on the source account (`target_account = destination`) and a `DEPOSIT` credit row on the destination account (`target_account = source`). This ensures incoming transfers appear in the recipient's statement and credit statistics without inflating outgoing daily withdrawal limits.
3. **Checking Monthly Withdrawal Count**: `CheckingAccount.monthlyWithdrawalCount` is tracked in memory during runtime and reset when `applyMonthlyInterestAndFees` executes, as the `accounts` table schema stores `balance` and `overdraft_limit`.
4. **Same-Account Transfers**: Attempting to transfer from an account to itself raises `InvalidAmountException` (mapped to HTTP `400 Bad Request`).
5. **Test Database Isolation**: `AccountDAOTest` targets `BankDB_Test` exclusively (never `BankDB`). If SQL Server TCP/IP is unavailable locally and `REQUIRE_SQLSERVER` is not `"true"`, JUnit skips `AccountDAOTest` via `Assumptions` so offline unit verification remains fast; CI sets `REQUIRE_SQLSERVER=true` against a SQL Server 2022 service container.

# Banking System (Java 17 + SQL Server JDBC + Spring Boot 3)

A production-quality Banking System featuring a shared plain-Java domain/service/DAO core, raw JDBC persistence on Microsoft SQL Server, an interactive Console CLI, a REST API with Swagger UI, a Bootstrap + Chart.js web dashboard, automated unit/integration/MockMvc/Selenium tests, and Docker support.

---

## Features

- **Account Management (OOP & Patterns)**:
  - `SavingsAccount` with 3% annual interest compounded monthly (`SavingsInterestStrategy`) and zero overdraft.
  - `CheckingAccount` with a `1000.00` default overdraft limit and excess-withdrawal monthly fees beyond 5 free withdrawals (`CheckingFeeStrategy`).
  - All monetary math uses `BigDecimal` with scale `2` and `RoundingMode.HALF_UP`.
- **Atomic Transfers & Concurrency**:
  - Atomic JDBC transactions (`setAutoCommit(false)`, `commit()`, `rollback()`).
  - Deadlock-free per-account `ReentrantLock` ordering + SQL Server `WITH (UPDLOCK, ROWLOCK)` row locks.
  - Configurable daily withdrawal + transfer-out limit (`5000.00` default).
- **Security & Compliance**:
  - BCrypt password hashing (`jBCrypt`), 3-attempt account lockout, admin unlock.
  - Role-based access control (`ADMIN`, `CUSTOMER`) with account ownership checks.
  - Bearer UUID token filter (`OncePerRequestFilter`) for REST endpoints.
  - `AuditService` logging all sensitive/failed operations to `audit_log` and SLF4J/Logback.
  - `FraudDetectionService` flagging transactions `> 5x` account average, `> 5` operations/minute, or above threshold (`10000.00` default) as `SUSPICIOUS` at `WARN` level.
- **Reporting & Exports**:
  - CSV, formatted TXT table, and OpenPDF account statement generation (`exports/`).
- **Dual Delivery**:
  - Interactive console UI (`--console`) and Spring Boot REST API + static Web Dashboard sharing the exact same `BankService`.

---

## Architecture

```mermaid
flowchart LR
    CLI[ConsoleMenu / Main] --> BS[BankService]
    CLI --> AS[AuthService]
    CLI --> ES[ExportService]
    UI[Web UI login/dashboard] --> REST[Spring Boot Controllers]
    REST --> TF[TokenAuthFilter]
    REST --> GEH[GlobalExceptionHandler]
    REST --> BS
    REST --> AS
    REST --> ES
    BS --> FDS[FraudDetectionService]
    BS --> AUD[AuditService]
    BS --> DAO[Raw JDBC DAOs]
    AS --> DAO
    AUD --> DAO
    DAO --> DB[(Microsoft SQL Server - BankDB)]
```

**Architecture Rule**: `model`, `factory`, `strategy`, `exception`, `dao`, `service`, `security`, `ui`, and `util` contain **zero Spring dependencies**. Spring Boot is used strictly for REST controllers, validation, Swagger, static UI hosting, and bean wiring in `BeanConfig`.

---

## Package Structure

```text
bank-system/
├── pom.xml
├── Dockerfile
├── docker-compose.yml
├── sql/schema.sql
├── docs/
│   ├── class-diagram.puml
│   ├── sequence-transfer.puml
│   └── erd.md
├── postman/BankSystem.postman_collection.json
└── src/
    ├── main/java/com/bank/
    │   ├── BankApplication.java
    │   ├── Main.java
    │   ├── config/          (BeanConfig, TokenAuthFilter)
    │   ├── controller/      (AuthController, AccountController, TransactionController, AdminController, GlobalExceptionHandler)
    │   ├── dao/             (DBConnection, CustomerDAO, AccountDAO, TransactionDAO, UserDAO, AuditLogDAO)
    │   ├── dto/             (CreateAccountRequest, AmountRequest, TransferRequest, LoginRequest, AccountResponse, ErrorResponse)
    │   ├── exception/       (BankException and 6 domain/security subclasses)
    │   ├── factory/         (AccountFactory)
    │   ├── model/           (Customer, Account, SavingsAccount, CheckingAccount, Transaction, User, AuditLog, enums)
    │   ├── security/        (PasswordUtil)
    │   ├── service/         (BankService, AuthService, AuditService, FraudDetectionService, ExportService)
    │   ├── strategy/        (FeeInterestStrategy, SavingsInterestStrategy, CheckingFeeStrategy)
    │   ├── ui/              (ConsoleMenu)
    │   └── util/            (AccountNumberGenerator, ValidationUtil)
    └── test/java/com/bank/...
```

---

## Design Patterns Used

| Pattern | Implementation | Purpose |
| :--- | :--- | :--- |
| **Singleton** | `com.bank.dao.DBConnection` | Centralizes JDBC config loading, schema initialization, and default admin seeding. |
| **Factory** | `com.bank.factory.AccountFactory` | Encapsulates instantiation of `SavingsAccount` and `CheckingAccount` with default strategies. |
| **Strategy** | `com.bank.strategy.FeeInterestStrategy` (`SavingsInterestStrategy`, `CheckingFeeStrategy`) | Decouples monthly interest and excess-withdrawal fee rules from `Account`. |
| **DAO (Data Access Object)** | `com.bank.dao.*DAO` | Isolates parameterized `PreparedStatement` SQL queries and supports transactional `Connection` passing. |
| **Page Object Model (POM)** | `com.bank.selenium.pages.*` | Encapsulates WebDriver locators and actions for maintainable Selenium UI tests. |

---

## Prerequisites (Local SQL Server)

1. **Java 17** and **Maven 3.9+**.
2. **Microsoft SQL Server** running locally:
   - Create database `BankDB` in SQL Server Management Studio (or run `sql/schema.sql`).
   - Enable **TCP/IP** in *SQL Server Configuration Manager* (port `1433`) and enable **SQL Server and Windows Authentication mode** (Mixed Mode) if using `sa`.
   - Copy `.env.example` to `.env` and set `DB_PASSWORD` (never commit `.env`).

---

## How to Run

### 1. Spring Boot Web Server + REST API + Web UI (Default)
```bash
export DB_PASSWORD="YourStrong@Passw0rd"   # PowerShell: $env:DB_PASSWORD="YourStrong@Passw0rd"
mvn spring-boot:run
# Or from packaged JAR:
mvn -DskipTests package
java -jar target/bank-system-1.0.0.jar
```
- **Web Dashboard**: http://localhost:8080/login.html
- **Swagger UI**: http://localhost:8080/swagger-ui.html

### 2. Console Application (`--console`)
```bash
java -jar target/bank-system-1.0.0.jar --console
```

### 3. Docker Compose (App + SQL Server 2022)
```bash
cp .env.example .env
docker compose up --build
```
Docker Compose starts SQL Server 2022, waits for health, creates `BankDB` automatically if missing, mounts `./exports`, and launches the app on port `8080`.

---

## Default Admin Credentials

- **Username**: `admin`
- **Password**: `Admin@123` (seeded with BCrypt hash on first database initialization if not present)

---

## REST API Endpoints

| Method | Endpoint | Access | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new `CUSTOMER` user |
| `POST` | `/api/auth/login` | Public | Authenticate and receive Bearer UUID token |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate active Bearer token |
| `POST` | `/api/accounts` | Authenticated | Open a new `SAVINGS` or `CHECKING` account |
| `GET` | `/api/accounts` | Authenticated | List own accounts (all accounts for `ADMIN`) |
| `GET` | `/api/accounts/{number}` | Owner / Admin | Get account details |
| `POST` | `/api/accounts/{number}/deposit` | Owner / Admin | Deposit positive amount |
| `POST` | `/api/accounts/{number}/withdraw` | Owner / Admin | Withdraw positive amount (enforces balance/overdraft/daily limit) |
| `POST` | `/api/transfer` | Owner / Admin | Atomic transfer between two accounts |
| `GET` | `/api/accounts/{number}/history` | Owner / Admin | Filtered history (`from`, `to`, `type`, `min`, `max`) |
| `GET` | `/api/accounts/{number}/statement.pdf` | Owner / Admin | Download PDF statement via OpenPDF |
| `GET` | `/api/accounts/{number}/stats` | Owner / Admin | Totals & last-6-months summary for Chart.js |
| `GET` | `/api/admin/audit-log` | `ADMIN` only | View security & fraud audit log |
| `POST` | `/api/admin/users/{username}/unlock` | `ADMIN` only | Unlock a locked user account |
| `POST` | `/api/admin/interest` | `ADMIN` only | Run monthly interest & fee batch across all accounts |

---

## Running Tests

- **Unit + MockMvc + JaCoCo Verification** (minimum 70% line coverage enforced):
  ```bash
  mvn clean verify
  ```
  JaCoCo report is generated at `target/site/jacoco/index.html`.
- **SQL Server Integration Tests (`BankDB_Test`)**:
  `AccountDAOTest` connects to `BankDB_Test` (creating it automatically). Set `REQUIRE_SQLSERVER=true` in CI to enforce execution against a live SQL Server TCP/IP instance.
- **Selenium Headless Chrome UI Tests**:
  ```bash
  mvn test -Pselenium
  ```

---

## Postman Instructions

1. Import `postman/BankSystem.postman_collection.json` into Postman.
2. Adjust collection variable `baseUrl` if needed (default `http://localhost:8080`).
3. Run requests in order (or use Postman Collection Runner): `2. Login Customer` automatically captures `{{token}}`, and account creation requests capture `{{accountNumber}}` and `{{secondAccountNumber}}`.

---

## Screenshots

- *Login Screen (`login.html`)*: `[Add screenshot here]`
- *Customer Dashboard & Chart.js (`dashboard.html`)*: `[Add screenshot here]`
- *Swagger UI (`/swagger-ui.html`)*: `[Add screenshot here]`

---

## Assumptions

1. **In-Memory Bearer Tokens**: `AuthService` stores bearer UUID tokens in an in-memory `ConcurrentHashMap` with a 60-minute TTL (no Spring Security/JWT). Active REST tokens reset when the server restarts.
2. **Transfer Ledger Representation**: An atomic transfer inserts two records into `transactions`: a `TRANSFER` debit row on the source account (`target_account = destination`) and a `DEPOSIT` credit row on the destination account (`target_account = source`). This ensures incoming transfers appear in the recipient's statement and credit statistics without inflating outgoing daily withdrawal limits.
3. **Checking Monthly Withdrawal Count**: `CheckingAccount.monthlyWithdrawalCount` is tracked in memory during runtime and reset when `applyMonthlyInterestAndFees` executes, as the `accounts` table schema stores `balance` and `overdraft_limit`.
4. **Same-Account Transfers**: Attempting to transfer from an account to itself raises `InvalidAmountException` (mapped to HTTP `400 Bad Request`).
5. **Test Database Isolation**: `AccountDAOTest` targets `BankDB_Test` exclusively (never `BankDB`). If SQL Server TCP/IP is unavailable locally and `REQUIRE_SQLSERVER` is not `"true"`, JUnit skips `AccountDAOTest` via `Assumptions` so offline unit verification remains fast; CI sets `REQUIRE_SQLSERVER=true` against a SQL Server 2022 service container.
