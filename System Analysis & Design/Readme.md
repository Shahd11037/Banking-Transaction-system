<div align="center">

# 🏦 Nexus Bank — Bank Transaction System

**A robust, enterprise-grade banking backend architecture built with clean Object-Oriented Design Patterns, Layered Architecture, and real-time Fraud Detection.**

[![Java](https://img.shields.io/badge/Java-17%2B-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)](https://www.oracle.com/java/)
[![SQL Server](https://img.shields.io/badge/SQL%20Server-CC2927?style=for-the-badge&logo=microsoft-sql-server&logoColor=white)](https://www.microsoft.com/en-us/sql-server)
[![JDBC](https://img.shields.io/badge/JDBC-Database%20Connectivity-007396?style=for-the-badge&logo=java&logoColor=white)]()
[![OpenPDF](https://img.shields.io/badge/OpenPDF-Statement%20Export-E34F26?style=for-the-badge&logo=adobe-acrobat-reader&logoColor=white)](https://github.com/LibrePDF/OpenPDF)
[![Architecture](https://img.shields.io/badge/Architecture-Layered%20%26%20Clean-2EA44F?style=for-the-badge)]()

</div>

---

## 📋 Table of Contents
- [Overview](#-overview)
- [Key Features & Role-Based Access](#-key-features--role-based-access)
- [System Architecture](#-system-architecture)
- [Design Patterns Applied](#-design-patterns-applied)
- [Database Schema (ERD)](#-database-schema-erd)
- [Tech Stack](#-tech-stack)
- [Getting Started](#-getting-started)

---

## 🌟 Overview

**Nexus Bank** is a comprehensive **Bank Transaction System** engineered to handle core banking operations securely and efficiently. It supports both **RESTful API clients** (secured via token authentication) and an interactive **Console CLI**, backed by a relational **Microsoft SQL Server** database via **JDBC**.

The system enforces strict business rules—including daily transfer limits, account lockout policies after 3 failed login attempts, automated monthly interest/fee adjustments, real-time fraud detection alerts, and downloadable PDF bank statements.

---

## 🔐 Key Features & Role-Based Access

| Role | Capabilities & Use Cases |
| :--- | :--- |
| **👤 Guest** | • Register a new customer profile<br>• Login to the system *(automatically locks account after **3 failed attempts**)* |
| **💳 Customer** | • Open **Savings** or **Checking** accounts<br>• View accounts list, account details, and account statistics<br>• **Deposit**, **Withdraw**, and **Transfer Money** *(enforces daily outflow limits & triggers fraud detection checks)*<br>• View full transaction history & **Download PDF Statements** |
| **🛡️ Admin** | • Open accounts on behalf of customers & unlock locked user accounts<br>• Apply **monthly interest & maintenance fees** across all accounts<br>• View **Admin Dashboard** (Total Deposits, Total Withdrawals, Cash Flow Charts, Financial Summary)<br>• Filter transactions by type/date & inspect system-wide **Audit Logs** |

---

## 🏗️ System Architecture

The application follows a strict **Multi-Layered Architecture** ensuring separation of concerns, maintainability, and testability:

```mermaid
flowchart TD
    Client["🌐 REST Client"] --> Security["🔒 Security Layer<br/>(TokenAuthFilter)"]
    Security --> Controllers["🎛️ Presentation Layer (Controllers)<br/>Auth | Account | Transaction | Admin"]
    Controllers -.->|Errors| ExHandler["⚠️ GlobalExceptionHandler"]
    
    CLI["💻 Console CLI"] --> Services
    Controllers --> Services["⚙️ Business Logic Layer (Services)<br/>AuthService | BankService | AuditService | FraudDetectionService | ExportService"]
    
    Services -.->|PDF Generation| OpenPDF["📄 OpenPDF Engine"]
    Services --> DAOs["🗄️ Data Access Layer (DAOs)<br/>AccountDAO | CustomerDAO | UserDAO | TransactionDAO | AuditLogDAO"]
    
    DAOs --> JDBC["🔌 DBConnection (JDBC)"]
    JDBC --> DB[("🛢️ SQL Server<br/>(BankDB)")]
