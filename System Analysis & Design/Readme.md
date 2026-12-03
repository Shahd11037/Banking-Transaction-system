<div align="center">

#  Analysis & Design
## 🏦 Breakpoint Bank — Bank Transaction System

[![Java](https://img.shields.io/badge/Language-Java-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.java.com/)
[![SQL Server](https://img.shields.io/badge/Database-SQL%20Server-CC2927?style=for-the-badge&logo=microsoft-sql-server&logoColor=white)](https://www.microsoft.com/sql-server)
[![Architecture](https://img.shields.io/badge/Architecture-N--Tier%20Layered-2EA44F?style=for-the-badge)](#4-layered-system-architecture)
[![Design Patterns](https://img.shields.io/badge/Patterns-Factory%20%7C%20Strategy%20%7C%20DAO-0969DA?style=for-the-badge)](#2-class-diagram--design-patterns)

**Breakpoint Bank** is a comprehensive, enterprise-grade banking transaction management system engineered in **Java**. Supporting both **RESTful APIs** and a **Console CLI**, the platform connects to a **Microsoft SQL Server** database (`BankDB`) and delivers secure account management, daily transaction limit enforcement, automated fraud detection, audit logging, and PDF statement generation.

</div>

---

## 📋 Table of Contents
- [Key System Capabilities](#-key-system-capabilities)
- [System Analysis & Design Diagrams](#-system-analysis--design-diagrams)
  - [1. Use Case Diagram](#1-use-case-diagram)
  - [2. Class Diagram & Design Patterns](#2-class-diagram--design-patterns)
  - [3. Entity-Relationship Diagram (ERD)](#3-entity-relationship-diagram-erd)
  - [4. Layered System Architecture](#4-layered-system-architecture)
- [Tech Stack](#-tech-stack)

---

## ✨ Key System Capabilities

### 👤 Customer Operations
* **Secure Authentication:** Registration and login protected by automatic account lockout after **3 failed login attempts**.
* **Account Management:** Open and manage **Savings** and **Checking** accounts (with configurable overdraft limits), view real-time balances, and inspect account statistics.
* **Core Banking Transactions:** Perform **Deposits**, **Withdrawals**, and **Money Transfers** with automated **Daily Outflow Limit** checks.
* **Statements & History:** View complete transaction logs and export official account statements as **PDF documents** via **OpenPDF**.

### 🛡️ Admin & Compliance Operations
* **Executive Dashboard & Analytics:** Track total deposits, total withdrawals, cash flow charts, active account metrics, and overall financial summaries.
* **User & Account Administration:** Open accounts on behalf of customers, unlock locked user accounts, and filter all system transactions by type and date.
* **Monthly Financial Processing:** Batch-apply monthly interest to savings accounts and maintenance fees to checking accounts.
* **Fraud Detection & Audit Trail:** Automated evaluation of suspicious activity (`FraudDetectionService`) to trigger fraud alerts, alongside a comprehensive `AuditLog` recording every system action.

---

## 📐 System Analysis & Design Diagrams

### 1. Use Case Diagram
Defines the functional boundaries and interactions across three primary actors:
* **Guest:** Can `Register` or `Login` (extended by `Lock User After 3 Failed Logins`).
* **Customer:** Inherits from Guest and manages accounts, statements, and transactions (`Deposit`, `Withdraw`, `Transfer Money`). High-risk transactions trigger `Raise Fraud Alert` (`«extend»`), while transfers enforce `Check Daily Limit` (`«include»`).
* **Admin:** Oversees system compliance, unlocks users, opens customer accounts, views audit logs and cash flow analytics, and runs `Apply Monthly Interest and Fees`.

### 2. Class Diagram & Design Patterns
Structured around clean Object-Oriented principles and industry-standard design patterns:
* **Domain Hierarchy:** An abstract `Account` entity extended by `SavingsAccount` and `CheckingAccount` (supporting `overdraftLimit` and `monthlyWithdrawalCount`), linked to `Customer`, `User` (`ADMIN` / `CUSTOMER`), `Transaction` (`DEPOSIT` / `WITHDRAW` / `TRANSFER`), and `AuditLog`.
* **Strategy Pattern (`FeeInterestStrategy`):** Decouples monthly financial adjustments via `SavingsInterestStrategy` and `CheckingFeeStrategy`.
* **Factory Pattern (`AccountFactory`):** Encapsulates and centralizes the creation of `SavingsAccount` and `CheckingAccount` instances.
* **DAO & Service Layers:** `BankService`, `FraudDetectionService`, and `AuditService` coordinate business rules while delegating persistence to `AccountDAO`, `TransactionDAO`, `CustomerDAO`, `UserDAO`, and `AuditLogDAO`.

### 3. Entity-Relationship Diagram (ERD)
Hosted on **Microsoft SQL Server (`BankDB`)**, the relational schema comprises five core tables:

| Table Name | Primary Key | Foreign Keys | Purpose & Columns |
| :--- | :--- | :--- | :--- |
| **`customers`** | `id` (`int`) | — | Stores customer profile records (`name`, `phone`). |
| **`users`** | `id` (`int`) | `customer_id` (`NULL`) | Stores login credentials (`username`, `password_hash`), `role`, `failed_attempts`, and `locked` flag. |
| **`accounts`** | `account_number` (`nvarchar`) | `customer_id` | Tracks `owner`, `type`, `balance`, `overdraft_limit`, and `created_at`. |
| **`transactions`** | `id` (`int`) | `account_number`, `target_account` (`NULL`) | Logs `type`, `amount`, and `date` for all deposits, withdrawals, and transfers. |
| **`audit_log`** | `id` (`int`) | *Logical references* | Records `username`, `action`, `details`, `account_number`, `flag`, and `timestamp` for compliance auditing. |

### 4. Layered System Architecture
The system enforces a strict **N-Tier Layered Architecture** separating interfaces, security, business logic, and persistence:
1. **Clients:** Accepts requests from both a **REST Client** and a **Console CLI**.
2. **Security Layer:** Intercepts incoming REST traffic via `TokenAuthFilter`.
3. **Presentation Layer (Controllers):** Routes requests through `AuthController`, `AccountController`, `TransactionController`, and `AdminController`, with centralized error handling via `GlobalExceptionHandler`.
4. **Business Layer (Services):** Executes core workflows across `AuthService`, `BankService`, `AuditService`, `FraudDetectionService`, and `ExportService` (integrated with **OpenPDF**).
5. **Data Access Layer (DAOs):** Communicates with **SQL Server (`BankDB`)** through `DBConnection (JDBC)`.

---

## 🛠️ Tech Stack

* **Core Language:** Java
* **Interfaces:** RESTful Web Services & Console CLI
* **Security:** Custom Token Authentication (`TokenAuthFilter`) & Password Hashing
* **Database:** Microsoft SQL Server (`BankDB`) via JDBC
* **PDF Reporting:** OpenPDF
* **Modeling & Design:** UML (Use Case, Class, ERD, and Component Architecture Diagrams)
