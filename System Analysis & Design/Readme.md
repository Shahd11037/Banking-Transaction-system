<div align="center">

# 🏦 BREAKPOINT BANK
### Enterprise Bank Transaction System & Core Banking Engine

[![Java](https://img.shields.io/badge/Java-Core_OOP-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)]()
[![SQL Server](https://img.shields.io/badge/SQL_Server-BankDB-CC2927?style=for-the-badge&logo=microsoft-sql-server&logoColor=white)]()
[![Architecture](https://img.shields.io/badge/Architecture-4--Tier_Layered-2EA44F?style=for-the-badge)]()
[![Patterns](https://img.shields.io/badge/Design_Patterns-Strategy_%7C_Factory_%7C_DAO-007396?style=for-the-badge)]()
[![PDF Export](https://img.shields.io/badge/Statements-OpenPDF-E34F26?style=for-the-badge)]()

*A clean-architecture banking backend engineered with strict Object-Oriented principles, real-time fraud detection, automated monthly financial adjustments, and dual-interface support (REST API & Console CLI).*

</div>

---

## 🎯 Executive Summary

**Nexus Bank** is a complete financial transaction processing system designed around enterprise-grade software engineering standards. Rather than relying on monolithic scripts, the system separates **Security**, **Presentation**, **Business Logic**, and **Data Persistence** into independent, testable layers backed by **Microsoft SQL Server (`BankDB`)** via **JDBC**.

> **Core Engineering Highlights:**
> - **Dual Entry Points:** Supports both secured **REST API** clients (via `TokenAuthFilter`) and an interactive **Console CLI**.
> - **Financial Precision:** Built using `BigDecimal` arithmetic and `LocalDateTime` auditing to guarantee zero rounding discrepancies.
> - **Proactive Risk Control:** Enforces daily outflow limits, automatic brute-force account lockouts, and real-time fraud evaluation on every money movement.

---

## 👥 Actors & System Capabilities

### 1. 👤 Guest (Unauthenticated User)
- **Account Registration:** Create a new customer profile and linked login credentials.
- **Secure Authentication:** Login with credential verification and password hashing.
  - *Security Extension:* Automatically **locks the user account after 3 consecutive failed login attempts**.

### 2. 💳 Customer (Account Holder)
- **Account Lifecycle:** Open new **Savings** or **Checking** accounts, view all owned accounts, inspect detailed balances, and track account statistics.
- **Core Financial Operations:**
  - **Deposit:** Credit funds into an active account.
  - **Withdraw:** Debit funds with balance and overdraft validation.
  - **Transfer Money:** Peer-to-peer / inter-account fund transfers.
  - *Automated Business Rules:* Every withdrawal and transfer automatically invokes **`Check Daily Limit`** (`<<include>>`) and triggers **`Raise Fraud Alert`** (`<<extend>>`) when suspicious patterns are detected.
- **Reporting & Auditing:** Browse complete transaction history and export official **PDF Bank Statements** powered by **OpenPDF**.

### 3. 🛡️ Admin (System & Financial Administrator)
- **Customer & Security Management:** Open accounts on behalf of customers, unlock locked user accounts, and monitor active account metadata.
- **Automated Monthly Processing:** Execute batch **`Apply Monthly Interest and Fees`** across all customer accounts.
- **Executive Dashboard & Analytics:**
  - Real-time metrics: **Total Deposits**, **Total Withdrawals**, **Cash Flow Chart**, and **Financial Summary**.
  - **Audit & Compliance:** Inspect all system transactions, filter records by type and date, and review the immutable **Audit Log** with security flags.

---

## 🏗️ 4-Tier Layered Architecture

The codebase is organized into strict architectural boundaries to ensure high cohesion and low coupling:

```text
[ REST Client ] ──▶ [ Security Layer: TokenAuthFilter ]
                           │
                           ▼
[ Presentation Layer ] ──▶ AuthController | AccountController | TransactionController | AdminController
                           │  └─ (GlobalExceptionHandler)
                           ▼
[ Business Layer ]     ──▶ AuthService | BankService | AuditService | FraudDetectionService | ExportService
       ▲                   │  └─ (OpenPDF Engine)
[ Console CLI ] ───────────┘
                           ▼
[ Data Access Layer ]  ──▶ AccountDAO | CustomerDAO | UserDAO | TransactionDAO | AuditLogDAO
                           │
                           ▼
[ Persistence ]        ──▶ DBConnection (JDBC) ──▶ SQL Server (BankDB)
