<a id="top"></a>

<div align="center">

<table>
  <tr>
    <td align="center" width="25%">
      <img src="https://raw.githubusercontent.com/Shahd11037/Banking-Transaction-system/main/Final%20Presentation%20%26%20Infographic/Screenshot%202026-12-07%20150210.png" alt="DEPI - Digital Egypt Pioneers Initiative" height="130">
    </td>
    <td align="center" width="50%">
      <h1>🏦 Breakpoint Bank</h1>
      <h3>Banking Transaction System</h3>
      <sub>Console CLI · REST API · Web Dashboard</sub>
    </td>
    <td align="center" width="25%">
      <img src="https://raw.githubusercontent.com/Shahd11037/Banking-Transaction-system/main/Final%20Presentation%20%26%20Infographic/Breakpoint%50logo%50v8.png" alt="Breakpoint - Split Pillar" height="130">
    </td>
  </tr>
</table>

**A standalone banking application with a Console CLI, REST API, and Web Dashboard — planned, documented, implemented, and tested end to end.**

[![Live Demo](https://img.shields.io/badge/🚀%20LIVE%20DEMO-Railway-0B0D0E?style=for-the-badge&logo=railway&logoColor=white)](https://break-point-bank-production.up.railway.app/)
[![DemoBlaze Automation](https://img.shields.io/badge/🤖%20UI%20AUTOMATION-DemoBlaze%20Repo-43B02A?style=for-the-badge&logo=selenium&logoColor=white)](https://github.com/Shahd11037/DemoBlazeAutomationTest)
[![Swagger](https://img.shields.io/badge/📘%20API%20DOCS-Swagger%20UI-85EA2D?style=for-the-badge&logo=swagger&logoColor=black)](#-rest-api)

![Java](https://img.shields.io/badge/JAVA-17-orange?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/SPRING%20BOOT-3.X-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![SQL Server](https://img.shields.io/badge/SQL%20SERVER-2022-CC2927?style=for-the-badge&logo=microsoftsqlserver&logoColor=white)
![Docker](https://img.shields.io/badge/DOCKER-COMPOSE-2496ED?style=for-the-badge&logo=docker&logoColor=white)
![Maven](https://img.shields.io/badge/MAVEN-BUILD-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![Selenium](https://img.shields.io/badge/SELENIUM-WEBDRIVER-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TESTNG-FRAMEWORK-FF7A00?style=for-the-badge)
![JUnit 5](https://img.shields.io/badge/JUNIT%205-MOCKITO-25A162?style=for-the-badge&logo=junit5&logoColor=white)
![Postman](https://img.shields.io/badge/POSTMAN-API%20TESTING-FF6C37?style=for-the-badge&logo=postman&logoColor=white)
![Jira](https://img.shields.io/badge/JIRA-TRACKING-0052CC?style=for-the-badge&logo=jira&logoColor=white)

🎓 **DEPI · Digital Egypt Pioneers Initiative — Track: Software Testing**

</div>

---

<div align="center">

| 📑 **67** | 🧩 **26** | 🔌 **15** | 🗄️ **5** | 🧪 **199** | ✅ **95.5%** |
|:---:|:---:|:---:|:---:|:---:|:---:|
| Functional requirements | Non-functional requirements | REST endpoints | Database tables | Test cases (practice apps) | Pass rate |

</div>

---

![Breakpoint Bank Infographic](https://raw.githubusercontent.com/Shahd11037/Banking-Transaction-system/main/Final%20Presentation%20%26%20Infographic/Breakpoint%20Bank%20Infographic.png)

---

## 📋 Table of Contents

- [📖 Project Overview](#-project-overview)
- [🚀 Live Demo](#-live-demo)
- [⚡ Quick Start](#-quick-start)
- [✨ Key Features](#-key-features)
- [🎯 Scope](#-scope)
- [🏛️ System Architecture](#️-system-architecture)
- [🗄️ Database Design](#️-database-design)
- [🔌 REST API](#-rest-api)
- [🧰 Technology Stack](#-technology-stack)
- [🔄 Project Lifecycle](#-project-lifecycle)
- [🗂️ Repository Structure](#️-repository-structure)
- [📐 Diagrams](#-diagrams)
- [⚙️ Getting Started](#️-getting-started)
- [🧪 Testing & Quality Assurance](#-testing--quality-assurance)
- [🤖 UI Automation Repository (DemoBlaze)](#-ui-automation-repository-demoblaze)
- [🔐 Security & Data Integrity](#-security--data-integrity)
- [👥 Team](#-team)
- [📄 License](#-license)

---

## 📖 Project Overview

**Breakpoint Bank** is a standalone banking application built on a shared core architecture (**Model**, **Service**, and **Data Access** layers) connected to a **Microsoft SQL Server** database. The same core logic is exposed through three interfaces:

| Interface | Description |
|-----------|-------------|
| 💻 **Console CLI** | Interactive menu-driven application for customers and administrators (started with the `--console` argument) |
| 🌐 **REST API** | Spring Boot API documented with Swagger UI at `/swagger-ui.html` |
| 📊 **Web Dashboard** | Bootstrap + Chart.js front end served by Spring Boot on port `8080` |

**Objective:** enable customers to manage Savings and Checking accounts and perform deposits, withdrawals, and fund transfers accurately and securely, while allowing administrators to supervise activity through audit logs, unlock locked accounts, and run monthly interest and fee cycles.

This repository is the **complete project package**. It follows the project from planning to final delivery, and every folder contains its own `README.md` with the details of that phase.

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🚀 Live Demo

The Web Dashboard is deployed on Railway and publicly accessible:

👉 **[break-point-bank-production.up.railway.app](https://break-point-bank-production.up.railway.app/)**

| Feature | Details |
|---------|---------|
| 🔑 Sign In | Log in with your username and password |
| 🆕 Create Account | Register with username, password, full name, and phone number |
| 🏦 Claim Code | Optional — use it only if the bank already created an account for you |

> ⚠️ This is a demo deployment for educational purposes. Please do not enter real personal or financial information.

---

## ⚡ Quick Start

```bash
git clone https://github.com/Shahd11037/Banking-Transaction-system.git
cd Banking-Transaction-system/Implementation/Breakpoint-Bank
cp .env.example .env          # set DB_PASSWORD
docker compose up --build     # app on http://localhost:8080
```

Then open **`http://localhost:8080`** for the dashboard or **`http://localhost:8080/swagger-ui.html`** for the API docs.

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## ✨ Key Features

<table>
<tr>
<td valign="top" width="33%">

### 👤 Customers
- 🔑 Registration and login with automatic **lockout after 3 consecutive failed attempts**
- 🏧 Create **Savings** and **Checking** accounts (Checking supports an overdraft limit, default 1000)
- 💸 **Deposit**, **Withdraw**, and **atomic Transfers** using `BigDecimal` (scale 2, `HALF_UP`)
- 🛑 **Daily outgoing limit** per account (default 5000, transfers included)
- 💳 Fee on Checking withdrawals beyond **5 free withdrawals per month**
- 📜 History with filters (date range, type, min/max amount) and account statistics
- 🧾 Statement export to **CSV**, **TXT**, and **PDF**, plus a transactions backup
- 📈 Dashboard with balance cards, a filterable table, and a monthly Chart.js chart

</td>
<td valign="top" width="33%">

### 🛠️ Administrators
- 📝 View the **audit log**
- 🔓 **Unlock** locked users
- 💰 Run the **monthly interest** (default 3% annual on Savings) and **fees** cycle
- 🏦 Create accounts on behalf of a customer using `ownerUsername`

</td>
<td valign="top" width="33%">

### 🕵️ System
- 🚨 **Fraud detection:** an operation is flagged `SUSPICIOUS` if its amount is more than 5× the account's average, if more than 5 operations occur within 1 minute, or if it is above a configurable threshold. Flagged operations are **logged but never blocked**.
- 🗒️ Every sensitive operation is written to the `audit_log` table
- 🐳 Docker Compose setup and ⚙️ GitHub Actions CI (`mvn -B verify` with JaCoCo coverage)

</td>
</tr>
</table>

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🎯 Scope

| ✅ In Scope | ❌ Out of Scope |
|------------|----------------|
| User registration and authentication | Real payment gateways and inter-bank integrations |
| Savings and Checking accounts | Multi-currency accounts |
| Deposit, Withdraw, atomic Transfer | Loans and credit card management |
| History, filtering, statistics, exports | Email or SMS notifications |
| Audit logging and suspicious activity detection | Persistent sessions across restarts (tokens are kept in memory) |
| Admin operations (audit log, unlock, interest & fees) | |
| Console, REST API, and Web Dashboard + Manual/Automated QA | |

### User Classes

| User | Privileges |
|------|-----------|
| **Guest** | Register and log in only |
| **Customer** | Create own accounts, deposit, withdraw, transfer, view own history and statements, export. Cannot access other customers' accounts |
| **Admin** | All customer operations on any account, create accounts for customers, view audit log, unlock users, trigger monthly interest and fees |

---

## 🏛️ System Architecture

Breakpoint Bank follows an **N-Tier Layered Architecture**. The core (model, service, DAO) has **no Spring dependency**, so `BankService` is shared by the console and the REST layer.

```mermaid
flowchart TB
    CLIENT["🌐 REST Client / Web Dashboard"] --> SEC["🔐 Security<br/>TokenAuthFilter"]
    CLI["💻 Console CLI"] --> BIZ
    SEC --> PRES["Presentation<br/>Auth · Account · Transaction · Admin Controllers<br/>+ GlobalExceptionHandler"]
    PRES --> BIZ["Business<br/>AuthService · BankService · AuditService<br/>FraudDetectionService · ExportService → OpenPDF"]
    BIZ --> DAO["Data Access (raw JDBC)<br/>AccountDAO · CustomerDAO · UserDAO<br/>TransactionDAO · AuditLogDAO"]
    DAO --> CONN["DBConnection (JDBC)"]
    CONN --> DB[("🗄️ SQL Server<br/>BankDB")]
```

**Design patterns:** `Singleton` (DBConnection) · `Factory` (AccountFactory) · `Strategy` (interest & fee calculation) · `DAO`

### 🔁 Transfer flow

```mermaid
flowchart LR
    A["Validate input"] --> B["Acquire per-account locks<br/>(ascending account number)"]
    B --> C["Start JDBC transaction"]
    C --> D["SELECT … FOR UPDATE"]
    D --> E["Debit + Credit<br/>+ record transactions"]
    E --> F{"Success?"}
    F -- yes --> G["Commit"]
    F -- no --> H["Rollback"]
    G --> I["Fraud check"]
    H --> J["Release locks"]
    I --> K["Audit log"]
    K --> J
```

> Locks are always taken in ascending account-number order, which prevents deadlocks between concurrent transfers.

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🗄️ Database Design

Data is stored in Microsoft SQL Server (`BankDB`; tests run on a separate `BankDB_Test`). Tables are created by `schema.sql` only if they do not already exist.

| Table | Purpose |
|-------|---------|
| `users` | Login credentials (BCrypt hash), role, failed-attempts counter, lock status |
| `customers` | Customer name and phone number |
| `accounts` | Savings and Checking accounts, balance, overdraft limit, owner |
| `transactions` | Every deposit, withdrawal, and transfer |
| `audit_log` | Sensitive operations and their `SUSPICIOUS` flag |

---

## 🔌 REST API

Full interactive documentation is available in **Swagger UI** at `/swagger-ui.html`.

| Method & Path | Access | Purpose |
|---------------|--------|---------|
| `POST /api/auth/register` · `/login` · `/logout` | Public (logout needs token) | Authentication |
| `POST /api/accounts` | Customer, Admin | Create an account (`ownerUsername` for Admin only) |
| `GET /api/accounts` | Customer (own), Admin (all) | List accounts |
| `GET /api/accounts/{number}` | Owner, Admin | Account details and balance |
| `POST /api/accounts/{number}/deposit` | Owner, Admin | Deposit |
| `POST /api/accounts/{number}/withdraw` | Owner, Admin | Withdraw |
| `POST /api/transfer` | Owner, Admin | Transfer between accounts |
| `GET /api/accounts/{number}/history` | Owner, Admin | Filtered transaction history |
| `GET /api/accounts/{number}/stats` | Owner, Admin | Account statistics |
| `GET /api/accounts/{number}/statement.pdf` | Owner, Admin | PDF statement |
| `GET /api/admin/audit-log` | Admin | View audit log |
| `POST /api/admin/users/{username}/unlock` | Admin | Unlock a user |
| `POST /api/admin/interest` | Admin | Apply monthly interest and fees |

**Error responses** are JSON `{timestamp, status, error, message, path}` with these codes:

| Code | Meaning |
|------|---------|
| `400` | Invalid amount |
| `401` | Authentication failed / missing or expired token |
| `403` | Access denied |
| `404` | Account not found |
| `422` | Insufficient funds / daily limit exceeded |
| `423` | Account locked |
| `500` | Any other error |

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🧰 Technology Stack

| Category | Technologies |
|----------|--------------|
| **Language & Build** | Java 17, Maven |
| **Framework** | Spring Boot 3.x (Web, Validation), springdoc-openapi |
| **Database** | Microsoft SQL Server 2022 via raw JDBC (`mssql-jdbc`) — no JPA/Hibernate |
| **Security** | jBCrypt, token-based sessions (no full Spring Security) |
| **Export** | OpenPDF |
| **Logging** | SLF4J + Logback |
| **Front End** | Bootstrap, Chart.js |
| **Containers** | Docker, Docker Compose |
| **Testing** | JUnit 5, Mockito, MockMvc, JaCoCo, Selenium WebDriver, TestNG, Extent Reports, Postman |
| **Project Tracking** | Jira |
| **Version Control & CI** | GitHub, GitHub Actions |

---

## 🔄 Project Lifecycle

The project followed the phases below. Each phase has its own folder, and its output feeds the next phase. Dates are from the project plan (October – December 2026).

```mermaid
flowchart LR
    P1["1️⃣ Planning"] --> P2["2️⃣ Literature<br/>Review"] --> P3["3️⃣ Requirements"] --> P4["4️⃣ Analysis<br/>& Design"] --> P5["5️⃣ Implementation"] --> P6["6️⃣ Testing"] --> P7["7️⃣ Final<br/>Presentation"]
```

| # | Phase | DEPI Industry | DEPI | Folder | Key Deliverables |
|---|-------|---------------|------|--------|------------------|
| 1 | **Project Planning & Management** | 2 Oct 2026 | 16 Oct 2026 | [`Project Planning & Management`](./Project%20Planning%20%26%20Management) | Project plan, scope, team roles, timeline, tools, risk matrix |
| 2 | **Literature Review** | 9 Oct 2026 | 16 Oct 2026 | [`Literature Review`](./Literature%20Review) | Research on banking systems, security, Java/Spring Boot, Selenium, Postman |
| 3 | **Requirements Gathering** | 9 Oct 2026 | 16 Oct 2026 | [`Requirements Gathering`](./Requirements%20Gathering) | Complete SRS (FR-01–FR-67, NFR-01–NFR-26) and diagrams |
| 4 | **System Analysis & Design** | 9 Oct 2026 | 6 Nov 2026 | [`System Analysis & Design`](./System%20Analysis%20%26%20Design) | Use Case, Class, Architecture, and ERD diagrams |
| 5 | **Implementation** | 16 Oct 2026 | 30 Nov 2026 | [`Implementation/Breakpoint-Bank`](./Implementation/Breakpoint-Bank) | Working Java/Spring Boot application, schema, Docker, README |
| 6 | **Testing Reports** | 16 Oct 2026 | 4 Dec 2026 | [`Testing Reports`](./Testing%20Reports) | Test plan, test cases, bug reports, test summary |
| 7 | **Final Presentation & Infographic** | 16 Oct 2026 | 4 Dec 2026 | [`Final Presentation & Infographic`](./Final%20Presentation%20%26%20Infographic) | Final slides and project infographic |

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🗂️ Repository Structure

Folders are listed in lifecycle order (GitHub itself displays them alphabetically).

```
Banking-Transaction-system/
│
├── 📄 README.md                                   ← You are here
│
├── 📁 Project Planning & Management/              ← 1️⃣ Plan the project
│   ├── Project Planning & Management - Breakpoint Bank .pdf
│   └── Readme.md
│
├── 📁 Literature Review/                          ← 2️⃣ Research the domain
│   ├── Litrature Review.pdf
│   └── Readme.md
│
├── 📁 Requirements Gathering/                     ← 3️⃣ Define what to build
│   ├── Requirements Gathering.pdf                    (SRS document)
│   ├── Use Case Diagram.png
│   ├── Sequece Diagram.drawio.png
│   ├── Architecture Diagram 1.drawio.png
│   ├── ERD.png
│   └── Readme.md
│
├── 📁 System Analysis & Design/                   ← 4️⃣ Design how to build it
│   ├── System Analysis & Design.pdf
│   ├── Use Case Diagram.png
│   ├── Class Diagram .drawio.png
│   ├── Architecture Diagram 1.drawio.png
│   ├── ERD Diagram .drawio.png
│   ├── ERD.png
│   └── Readme.md
│
├── 📁 Implementation/                             ← 5️⃣ Build it
│   └── 📁 Breakpoint-Bank/
│       ├── .github/workflows/                        (CI pipeline)
│       ├── docs/                                     (project documentation)
│       ├── sql/                                      (database schema & scripts)
│       ├── src/                                      (Java source code & tests)
│       ├── .env.example                              (environment variables template)
│       ├── .gitignore
│       ├── Dockerfile
│       ├── docker-compose.yml
│       ├── pom.xml
│       └── README.md
│
├── 📁 Testing Reports/                            ← 6️⃣ Verify it
│   ├── Testing Report DEPI.pdf
│   ├── Testing Report DEPI.docx
│   └── Readme.md
│
└── 📁 Final Presentation & Infographic/           ← 7️⃣ Present it
    ├── Breakpoint Bank Infographic.pdf
    ├── Breakpoint Bank Infographic.png
    ├── Breakpoint Bank Manual, Automation & API Testing.pptx
    ├── Breakpoint logo v8.png                        (Breakpoint logo)
    ├── Screenshot 2026-12-07 150210.png              (DEPI logo)
    └── Readme.md
```

> 🔗 The **DemoBlaze UI automation** project lives in its own repository: [Shahd11037/DemoBlazeAutomationTest](https://github.com/Shahd11037/DemoBlazeAutomationTest).

---

## 📐 Diagrams

<details>
<summary><b>🧑‍💼 Use Case Diagram</b></summary>
<br>

![Use Case Diagram](./System%20Analysis%20%26%20Design/Use%20Case%20Diagram.png)

</details>

<details>
<summary><b>🧩 Class Diagram</b></summary>
<br>

![Class Diagram](./System%20Analysis%20%26%20Design/Class%20Diagram%20.drawio.png)

</details>

<details>
<summary><b>🏛️ Architecture Diagram</b></summary>
<br>

![Architecture Diagram](./System%20Analysis%20%26%20Design/Architecture%20Diagram%201.drawio.png)

</details>

<details>
<summary><b>🗄️ Entity Relationship Diagram (ERD)</b></summary>
<br>

![ERD](./System%20Analysis%20%26%20Design/ERD.png)

</details>

<details>
<summary><b>🔄 Sequence Diagram (Transfer)</b></summary>
<br>

![Sequence Diagram](./Requirements%20Gathering/Sequece%20Diagram.drawio.png)

</details>

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## ⚙️ Getting Started

> The full guide is in [`Implementation/Breakpoint-Bank/README.md`](./Implementation/Breakpoint-Bank). Below is a quick start.

### ✅ Prerequisites

- Java 17
- Maven 3.8+
- Docker & Docker Compose
- (Optional) Microsoft SQL Server 2022 with **TCP/IP enabled**, if running without Docker

### 🐳 Run with Docker (recommended)

```bash
# 1. Clone the repository
git clone https://github.com/Shahd11037/Banking-Transaction-system.git
cd Banking-Transaction-system/Implementation/Breakpoint-Bank

# 2. Configure environment variables (set DB_PASSWORD)
cp .env.example .env

# 3. Build and start the database and the application
docker compose up --build
```

Docker Compose waits until SQL Server is healthy, creates `BankDB` if it does not exist, and starts the app on port **8080** with a persistent volume for data and exports.

### 🛠️ Run locally with Maven

```bash
cd Implementation/Breakpoint-Bank

mvn clean install

# Web server + REST API + Web Dashboard (default, port 8080)
mvn spring-boot:run

# Console application
mvn spring-boot:run -Dspring-boot.run.arguments=--console
```

### 🔗 Useful URLs (local)

| Resource | URL |
|----------|-----|
| Web Dashboard | `http://localhost:8080` |
| Swagger UI | `http://localhost:8080/swagger-ui.html` |

> 🗄️ Database scripts are in the [`sql/`](./Implementation/Breakpoint-Bank/sql) folder. A default `ADMIN` user (`admin`) is created on first start if none exists; see the implementation README for credentials. The database password comes from the `DB_PASSWORD` environment variable or the `.env` file.

---

## 🧪 Testing & Quality Assurance

### 1) Application tests (Breakpoint Bank)

| Area | Details |
|------|---------|
| **Unit & integration** | JUnit 5, Mockito, MockMvc |
| **UI automation** | Selenium WebDriver (stable `id` attributes on every interactive element) |
| **Coverage** | JaCoCo — the build fails below **70%** coverage (target 80%) |
| **Isolation** | Tests run against a separate `BankDB_Test` database and never touch `BankDB` |
| **CI** | GitHub Actions runs `mvn -B verify` and publishes the JaCoCo report |

### 2) DEPI Testing Report (practice applications)

As part of the **Software Testing** track, the team performed manual, UI automation, and API testing on three practice applications. Full details are in [`Testing Reports`](./Testing%20Reports).

| Testing Type | Application | Tools | Test Cases | Passed | Failed |
|--------------|-------------|-------|-----------:|-------:|-------:|
| 🖐️ Manual | Demo Web Shop | Jira | 139 | 130 | 9 |
| 🤖 UI Automation | DemoBlaze ([repo](https://github.com/Shahd11037/DemoBlazeAutomationTest)) | Java, Selenium WebDriver, TestNG, Maven, Extent Reports (Page Object Model) | 28 | 28 | 0 |
| 🔌 API | Trello API | Postman | 32 | 32 | 0 |
| **Total** | | | **199** | **190** | **9** |

**Pass rate: 95.5% (190 / 199)**

**Defects:** 9 defects found in Demo Web Shop — **0 Critical, 0 High, 3 Medium, 6 Low**. All are marked **Done** in Jira. Six relate to input validation (names, card holder name, phone, postal code, newsletter email); the other three relate to search error handling, the cart counter, and the wishlist button.

**Manual testing modules:** Product Discovery & Catalog · Authentication & Customer Profile · Shopping Cart & Wishlist · Checkout & Order Management · Customer Engagement & Product Interactions · Navigation, Newsletter & Address Management.

**Environment:** Windows 11 · Chrome, Edge · Java · Selenium WebDriver + TestNG · Postman.

**Next steps:** retest the fixed defects, add input validation on the affected fields, and keep the failed scenarios in the regression suite.

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 🤖 UI Automation Repository (DemoBlaze)

The UI automation work for the **DemoBlaze** e-commerce site is published as a separate repository:

[![GitHub Repo](https://img.shields.io/badge/GitHub-DemoBlazeAutomationTest-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Shahd11037/DemoBlazeAutomationTest)

👉 **[github.com/Shahd11037/DemoBlazeAutomationTest](https://github.com/Shahd11037/DemoBlazeAutomationTest)**

| Item | Details |
|------|---------|
| **Application under test** | [DemoBlaze](https://www.demoblaze.com/index.html) |
| **Stack** | Java · Selenium WebDriver · TestNG · Maven |
| **Design pattern** | Page Object Model (POM) |
| **Reporting** | Extent Reports (HTML report with failure screenshots) |
| **Browser** | Microsoft Edge |
| **Suite runner** | `testing.xml` (TestNG suite) |

**Covered modules:**

| Module | Scenarios |
|--------|-----------|
| 🔑 **Authentication** | Sign-up (valid, existing user, empty fields), login (valid, invalid, unregistered user), logout |
| 🏠 **Homepage & Catalog** | Homepage load, categories (Phones, Laptops, Monitors), category filter, product details |
| 🛒 **Product & Cart** | Add multiple products, cart total, remove products, total recalculation, empty cart |
| 💳 **Checkout** | Place Order modal, valid / empty / partial forms, purchase confirmation, close modal |

**Quick run:**

```bash
git clone https://github.com/Shahd11037/DemoBlazeAutomationTest.git
# Open in IntelliJ IDEA → let Maven resolve dependencies
# Right-click testing.xml → Run 'testing.xml'
# The Extent report is generated at reports/myReport.html
```

---

## 🔐 Security & Data Integrity

- 🔑 Passwords are stored only as **BCrypt hashes** and are never logged
- 🔒 **Account lockout** after 3 consecutive failed logins; unlocking is an admin operation (`HTTP 423` for locked users)
- 🎟️ **Token-based authentication** (random UUID with expiry); tokens are invalidated on logout and kept in memory
- 🛡️ **Ownership checks** — customers can access only their own accounts (`HTTP 403` otherwise)
- 🧱 All SQL uses **`PreparedStatement`** — no string concatenation of user input
- ✅ Request DTOs validated with Jakarta Validation
- 💰 Money uses **`BigDecimal` (scale 2, `HALF_UP`)** everywhere — never floating-point
- 🔁 Transfers are **atomic JDBC transactions** (commit / rollback) with ordered per-account locks and database row locks to prevent race conditions and deadlocks
- 🚨 Suspicious activity is flagged `SUSPICIOUS` and stored in the audit log
- 🗝️ No secrets are hard-coded; `DB_PASSWORD` comes from the environment or `.env`

### 📋 Requirements at a glance

The full SRS contains **67 functional requirements (FR-01 – FR-67)** and **26 non-functional requirements (NFR-01 – NFR-26)**, with a traceability matrix linking requirements to test cases. See [`Requirements Gathering`](./Requirements%20Gathering).

<div align="right"><a href="#top">⬆️ Back to top</a></div>

---

## 👥 Team

| Member | Role | Contributions |
|--------|------|---------------|
| **Mustafa Mohamed** | Requirements Analyst (Transactions & Admin) & QA Engineer | SRS functional requirements for Transactions, History, Export & Administration (FR-22 – FR-44); manual QA (Product Discovery & Catalog, Navigation, Newsletter & Address Management); UI automation (Home page & catalog) |
| **Rawan Khaled** | Project Manager & QA Engineer | Project planning & management; SRS Interfaces & Traceability Matrix (FR-45 – FR-67, NFR-01 – NFR-26); manual QA (Customer Engagement & Product Interactions); UI automation (Sign-up flow) |
| **Mariam Ayman** | Documentation Lead & QA Engineer | Initial SRS (Introduction, Scope, Overall Description, User Classes); manual QA (Authentication & Customer Profile); UI automation (Login & Logout flow) |
| **Jody Ahmed** | Requirements Analyst (Auth & Accounts) & QA Engineer | SRS functional requirements for Authentication & Account Management (FR-01 – FR-21); manual & UI automation (Shopping Cart & Wishlist) |
| **Shahd Hussein** | Repository Lead & Requirements Analyst | Core repository coordination; SRS for Audit/Fraud, Console, REST/Web UI & Non-Functional Requirements; manual & UI automation (Checkout & Product modules) |

> 📌 Full details are in [`Project Planning & Management`](./Project%20Planning%20%26%20Management).

---

## 📄 License

This project was developed for educational purposes as part of the **DEPI** program.

---

<div align="center">

<img src="https://raw.githubusercontent.com/Shahd11037/Banking-Transaction-system/main/Final%20Presentation%20%26%20Infographic/Screenshot%202026-12-07%20150210.png" alt="DEPI" height="60">
&nbsp;&nbsp;&nbsp;&nbsp;
<img src="https://raw.githubusercontent.com/Shahd11037/Banking-Transaction-system/main/Final%20Presentation%20%26%20Infographic/Breakpoint%20logo%20v8.png" alt="Breakpoint" height="60">

⭐ If you found this project useful, consider giving it a star!

**Built with ❤️ by the Breakpoint Bank team**

<a href="#top">⬆️ Back to top</a>

</div>
