<div align="center">

# 🏦 Breakpoint Bank & Software Testing Suite

**Enterprise-Grade Standalone Banking Backend Architecture paired with Console CLI, REST API, Web UI & Automated QA**

![Java](https://img.shields.io/badge/JAVA-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/SPRING%20BOOT-3.X-brightgreen?style=for-the-badge&logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20SERVER-2022-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![Docker](https://img.shields.io/badge/DOCKER-COMPOSE-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Selenium](https://img.shields.io/badge/SELENIUM-WEBDRIVER-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![JUnit5](https://img.shields.io/badge/JUNIT%205-MOCKITO-25A162?style=for-the-badge&logo=junit5&logoColor=white)

</div>

---

## 📋 Table of Contents

* [📖 Project Overview](#-project-overview)
* [🏛️ System Architecture & Design Patterns](#️-system-architecture--design-patterns)
* [👥 User Classes & Use Cases](#-user-classes--use-cases)
* [🔄 Transaction Workflow (Sequence Diagram)](#-transaction-workflow-sequence-diagram)
* [🗄️ Database Schema (ERD)](#️-database-schema-erd)
* [🔐 Security Engineering & Fraud Detection](#-security-engineering--fraud-detection)
* [🌐 REST API Endpoints](#-rest-api-endpoints)
* [⚙️ Technology Stack](#️-technology-stack)
* [🚀 Getting Started & Deployment](#-getting-started--deployment)
* [🧪 Software Quality Assurance & Testing](#-software-quality-assurance--testing)
* [⚠️ Known Limitations](#️-known-limitations)

---

## 📖 Project Overview

**Breakpoint Bank** is a standalone banking application built around a framework-independent shared core (`model`, `service`, and `DAO` layers). It enables customers to manage **Savings** and **Checking** accounts, execute atomic financial transactions (**Deposits**, **Withdrawals**, and **Transfers**), view analytics, and export statements (**CSV**, **TXT**, and **PDF**), while empowering administrators to supervise system operations, audit logs, and monthly interest/fee runs.

The system exposes **three distinct interfaces** over the exact same business logic core:
1. **Interactive Console CLI** (`--console` argument)
2. **RESTful API** documented via Swagger UI (`/swagger-ui.html`)
3. **Responsive Web Dashboard** built with Bootstrap and Chart.js

---

## 🏛️ System Architecture & Design Patterns

The application enforces strict separation of concerns using **Raw JDBC** (no JPA/Hibernate) and zero Spring dependencies inside the core banking engine:

* **Singleton Pattern (`DBConnection`):** Manages centralized JDBC database connectivity.
* **Factory Pattern (`AccountFactory`):** Encapsulates creation logic for `SAVINGS` and `CHECKING` accounts.
* **Strategy Pattern:** Dynamically calculates and applies monthly interest (`3%` default annual rate for Savings) and overdraft/withdrawal fees (Checking accounts beyond 5 free monthly withdrawals).
* **Concurrency & Deadlock Prevention:** Uses per-account locks acquired in ascending order of account numbers combined with database row locks (`FOR UPDATE`) and `BigDecimal` (`scale 2`, `RoundingMode.HALF_UP`) arithmetic.

<div align="center">
  <img src="./Architecture%20Diagram%201.drawio.png" alt="Breakpoint Bank Architecture Diagram" width="85%" />
  <p><em>Figure 1: Layered System Architecture (Security, Controllers, Shared Core Services, DAOs & SQL Server)</em></p>
</div>

---

## 👥 User Classes & Use Cases

| User Class | Technical Level | Core Capabilities & Privileges |
| :--- | :--- | :--- |
| **Unauthenticated Visitor** | Low | Register a new customer profile (`CUSTOMER` role) and log in to the system. |
| **Customer** | Low | Open own Savings/Checking accounts, deposit, withdraw, transfer (up to `5000` daily limit), view statistics, filter history, and export statements (CSV, TXT, PDF). |
| **Admin** | Medium | Perform all customer operations on any account, open accounts on behalf of customers (`ownerUsername`), inspect the `audit_log`, unlock locked accounts, and trigger monthly interest/fees. |

<div align="center">
  <img src="./Use%20Case%20Diagram.png" alt="Breakpoint Bank Use Case Diagram" width="85%" />
  <p><em>Figure 2: System Use Case Diagram for Guest, Customer, and Admin Roles</em></p>
</div>

---

## 🔄 Transaction Workflow (Sequence Diagram)

Every balance-changing operation follows a strict multi-step pipeline: input validation, ordered lock acquisition, JDBC transaction management (`setAutoCommit(false)`), row-level locking, atomic debit/credit execution, fraud evaluation, and guaranteed resource cleanup.

<div align="center">
  <img src="./Sequece%20Diagram.drawio.png" alt="Transfer Money Sequence Diagram" width="85%" />
  <p><em>Figure 3: Atomic Money Transfer Execution & Fraud Detection Sequence</em></p>
</div>

---

## 🗄️ Database Schema (ERD)

Data is persisted in **Microsoft SQL Server 2022** (`BankDB`) initialized via `schema.sql` using `DATETIME2` timestamps and `DECIMAL` monetary columns:

* **`customers`**: Stores customer profile details (`id`, `name`, `phone`).
* **`users`**: Stores authentication credentials (`username`, `password_hash`, `role`, `failed_attempts`, `locked`, `customer_id`).
* **`accounts`**: Tracks account metadata (`account_number`, `customer_id`, `owner`, `type`, `balance`, `overdraft_limit`, `created_at`).
* **`transactions`**: Records every financial movement (`id`, `account_number`, `type`, `amount`, `target_account`, `date`) indexed on `(account_number, date)`.
* **`audit_log`**: Logs all sensitive actions alongside fraud detection flags (`NORMAL` / `SUSPICIOUS`).

<div align="center">
  <img src="./ERD.png" alt="Breakpoint Bank Entity Relationship Diagram" width="80%" />
  <p><em>Figure 4: Entity-Relationship Diagram (ERD)</em></p>
</div>

---

## 🔐 Security Engineering & Fraud Detection

* **Authentication & Lockout:** Passwords are hashed using **jBCrypt** (`PasswordUtil`). Accounts automatically lock after **3 consecutive failed login attempts** (returning `HTTP 423 Locked`) until unlocked by an Admin.
* **Token-Based Session Management:** Successful REST logins issue a random expiring UUID token validated by `TokenAuthFilter`.
* **SQL Injection Prevention:** 100% parameterized `PreparedStatement` queries with zero string concatenation.
* **Real-Time Fraud Flagging (Non-Blocking):** Operations are flagged as `SUSPICIOUS` in `audit_log` (and logged at `WARN` level via SLF4J) if:
  1. The transaction amount exceeds **5×** the account's historical average.
  2. More than **5 operations** occur within **1 minute**.
  3. The amount exceeds a configurable threshold.

---

## 🌐 REST API Endpoints

Full interactive API documentation is available at `/swagger-ui.html`.

| Method | Endpoint | Allowed Role(s) | Description |
| :--- | :--- | :--- | :--- |
| `POST` | `/api/auth/register` | Public | Register a new customer user and linked customer record |
| `POST` | `/api/auth/login` | Public | Authenticate user and issue UUID session token |
| `POST` | `/api/auth/logout` | Authenticated | Invalidate active session token |
| `POST` | `/api/accounts` | `CUSTOMER`, `ADMIN` | Create a new Savings or Checking account (`ownerUsername` for Admin) |
| `GET` | `/api/accounts` | `CUSTOMER`, `ADMIN` | List own accounts (Customer) or all system accounts (Admin) |
| `GET` | `/api/accounts/{number}` | Owner, `ADMIN` | Retrieve specific account details and balance |
| `POST` | `/api/accounts/{number}/deposit` | Owner, `ADMIN` | Deposit positive funds into an account |
| `POST` | `/api/accounts/{number}/withdraw` | Owner, `ADMIN` | Withdraw funds (enforcing daily limits & overdraft rules) |
| `POST` | `/api/transfer` | Owner, `ADMIN` | Atomically transfer funds between two distinct accounts |
| `GET` | `/api/accounts/{number}/history` | Owner, `ADMIN` | Query transaction history with type, date, and amount filters |
| `GET` | `/api/accounts/{number}/stats` | Owner, `ADMIN` | Get total deposits, withdrawals, count, and 6-month summary |
| `GET` | `/api/accounts/{number}/statement.pdf` | Owner, `ADMIN` | Generate and download a PDF account statement (OpenPDF) |
| `GET` | `/api/admin/audit-log` | `ADMIN` | Retrieve full system audit and fraud detection logs |
| `POST` | `/api/admin/users/{username}/unlock` | `ADMIN` | Unlock a locked user account and reset failed attempts |
| `POST` | `/api/admin/interest` | `ADMIN` | Trigger monthly interest accrual and fee deductions |

---

## ⚙️ Technology Stack

| Layer / Domain | Technologies & Libraries |
| :--- | :--- |
| **Core Backend** | Java 17, Maven, Raw JDBC (`mssql-jdbc`), SLF4J & Logback |
| **Web & API Layer** | Spring Boot (Web, Validation), SpringDoc OpenAPI (Swagger UI) |
| **Frontend Dashboard** | HTML5, Bootstrap (Responsive UI), Chart.js |
| **Security & Reporting** | jBCrypt, OpenPDF (PDF Statements), UTF-8 CSV & TXT Exporters |
| **Database & DevOps** | Microsoft SQL Server 2022, Docker, Docker Compose, GitHub Actions CI |
| **Testing & Quality** | JUnit 5, Mockito, Selenium WebDriver, JaCoCo (≥ 70% coverage gate), Sonar-compliant |

---

## 🚀 Getting Started & Deployment

### 1. Environment Configuration
Create a `.env` file in the project root and set your database password (never hard-coded):
```env
DB_PASSWORD=YourStrongPassword123!
