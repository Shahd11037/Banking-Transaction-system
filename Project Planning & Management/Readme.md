<div align="center">

# 🏦 Breakpoint Bank — 📊 Project Planning & Management

**DEPI / DEPI Industry — Project Documentation, Roadmap, Team Roles & Risk Matrix**

![Program](https://img.shields.io/badge/PROGRAM-DEPI%20%2F%20DEPI%20INDUSTRY-0A66C2?style=for-the-badge)
![Date](https://img.shields.io/badge/DATE-OCTOBER%202026-6C47FF?style=for-the-badge)
![Stack](https://img.shields.io/badge/JAVA%2017-SPRING%20BOOT%20%7C%20SQL%202022-E67E22?style=for-the-badge)
![QA](https://img.shields.io/badge/QA-SELENIUM%20%7C%20POSTMAN%20%7C%20JUNIT5-27AE60?style=for-the-badge)

</div>

---

## 📋 Table of Contents

* [🎯 1. Project Overview, Objective & Scope](#-1-project-overview-objective--scope)
* [👥 2. Team Members & Roles](#-2-team-members--roles)
* [🗓️ 3. Project Timeline](#️-3-project-timeline)
* [🛠️ 4. Tools & Technologies](#️-4-tools--technologies)
* [🛡️ 5. Risk Management & Mitigation Plan](#️-5-risk-management--mitigation-plan)

---

## 🎯 1. Project Overview, Objective & Scope

### 1.1 Project Overview
**Breakpoint Bank** is a standalone banking application built on a shared core architecture (**Model**, **Service**, and **Data Access** layers) connected to a **Microsoft SQL Server** database. The system exposes three interfaces over the same core logic: a **Console Application**, a **REST API**, and a **Web Dashboard**.

### 1.2 Project Objective
The objective of Breakpoint Bank is to enable customers to manage **Savings** and **Checking** accounts and perform essential banking operations—including **deposits**, **withdrawals**, and **fund transfers**—accurately and securely, while allowing administrators to supervise system activities via **audit logs**, **unlock locked accounts**, and run **monthly interest and fee cycles**.

### 1.3 Project Scope

#### ✅ In Scope
* User registration and authentication with automatic lockout after **3 consecutive failed login attempts**.
* Creation and management of **Savings** and **Checking** accounts (including overdraft limits for Checking accounts and daily outgoing limits).
* Core financial transactions: **Deposit**, **Withdraw**, and atomic **Transfers** using `BigDecimal` (`scale 2`, `HALF_UP`).
* Transaction history, multi-criteria filtering, account statistics, and statement exports (**CSV**, **TXT**, and **PDF**).
* Audit logging and suspicious activity detection (`SUSPICIOUS` flag without blocking operations).
* Administrative operations (viewing audit logs, unlocking locked users, and applying monthly interest and fees).
* Multi-interface support (**Console UI**, **REST API with Swagger UI**, **Web Dashboard**) and **Manual / Automated QA testing**.

#### 🚫 Out of Scope
* Real payment gateways and external inter-bank integrations.
* Multi-currency accounts.
* Loans and credit card management.
* Email or SMS notifications.
* Persistent login sessions across application restarts (tokens are stored in memory).

* 📄 **Planning Document Reference:** [Project Planning & Management - Breakpoint Bank .pdf](./Project%20Planning%20&%20Management%20-%20Breakpoint%20Bank%20.pdf)

---

## 👥 2. Team Members & Roles

| Team Member | Primary Roles & Responsibilities |
| :--- | :--- |
| **Rawan Khaled** | Project Planning & Management; SRS Interfaces & Traceability Matrix (`FR-45` to `FR-67`, `NFR-01` to `NFR-26`); Manual QA (Customer Engagement & Product Interactions); UI Automation Testing (Signup flow using Selenium). |
| **Mariam Ayman** | Initial SRS Documentation (Introduction, Scope, Overall Description, User Classes); Manual QA (Authentication & Customer Profile); UI Automation Testing (Login flow using Selenium). |
| **Jody Ahmed** | SRS Functional Requirements for Authentication & Account Management (`FR-01` to `FR-21`); Manual & UI Automation Testing (Shopping Cart & Wishlist management). |
| **Shahd Hussein** | Core Project Repository Coordination; SRS Audit/Fraud, Console, REST/Web UI & Non-Functional Requirements; Manual & UI Automation Testing (Checkout & Product modules). |
| **Mustafa Mohamed** | SRS Functional Requirements for Transactions, History, Export & Administration (`FR-22` to `FR-44`); Manual QA (Navigation, Newsletter, Product Discovery & Catalog); UI Automation Testing (Home page tests). |

---

## 🗓️ 3. Project Timeline

All project documents and deliverables are uploaded and maintained on **GitHub**.

| Milestone / Item | DEPI Industry | DEPI | Key Deliverables |
| :--- | :---: | :---: | :--- |
| **Project Planning & Management** | 2 Oct 2026 | 16 Oct 2026 | Project Plan, Scope, Team Roles, Timeline, Tools, Risk Matrix |
| **Literature Review** | 9 Oct 2026 | 16 Oct 2026 | Research on banking systems, Java/Spring Boot, Selenium, Postman |
| **Requirements Gathering** | 9 Oct 2026 | 16 Oct 2026 | Complete SRS Document (`FR-01`–`FR-67`, `NFR-01`–`NFR-26`, Diagrams) |
| **System Analysis & Design** | 9 Oct 2026 | 6 Nov 2026 | Use Case, Class, Sequence, Architecture, and ERD Diagrams |
| **Implementation (Source Code & Execution)** | 16 Oct 2026 | 30 Nov 2026 | Working Java/Spring Boot Application, `schema.sql`, Docker, README |
| **Final Presentation & Testing** | 16 Oct 2026 | 4 Dec 2026 | Test Plan, Test Cases, Bug Reports, Test Summary, Final Slides |

---

## 🛠️ 4. Tools & Technologies

* **Java (Java 17 & Maven):** Used to build the core banking business logic, data access layer (raw JDBC), and manage project builds and dependencies.
* **Spring Boot:** Used to expose RESTful APIs (documented via Swagger UI) and serve the Web Dashboard on port `8080`.
* **Microsoft SQL Server (SQL Server 2022):** Used as the relational database (`BankDB` and `BankDB_Test`) to store users, customers, accounts, transactions, and audit logs.
* **Selenium:** Used to automate end-to-end user interface (UI) test cases across web pages.
* **Postman:** Used to test REST API endpoints, verify token authentication, and validate HTTP status codes (`200`, `400`, `401`, `403`, `404`, `422`, `423`).
* **GitHub:** Used for version control, team collaboration, hosting source code and documentation, and running CI pipelines (`mvn -B verify` with JaCoCo coverage).

---

## 🛡️ 5. Risk Management & Mitigation Plan

| Risk Description | Likelihood | Mitigation / Resolution Plan |
| :--- | :---: | :--- |
| **Database Connection Failures (SQL Server):** Disabled TCP/IP protocol, missing `DB_PASSWORD` environment variable, or SQL Server container not ready on startup. | **High** | Document TCP/IP setup and `.env` / `DB_PASSWORD` configuration clearly in `README.md`, enforce Docker health checks before starting the app, and verify connectivity early. |
| **Code & Document Merge Conflicts on GitHub:** Overwriting updates when multiple team members push changes simultaneously. | **Medium** | Use dedicated feature branches, require Pull Request reviews before merging into `main`, and maintain clear task ownership. |
| **Selenium UI Test Failures:** Automated scripts breaking due to changes in frontend HTML elements or locators. | **Medium** | Enforce stable `id` attributes on all interactive UI elements (e.g., `login-btn`, `deposit-amount`, `error-msg`) and review locators regularly. |
| **Financial Calculation & Concurrency Errors:** Precision loss in monetary values, race conditions during simultaneous transfers, or bypassing daily/overdraft limits. | **Medium** | Strictly use `BigDecimal` (`scale 2`, `HALF_UP`) instead of floating-point types, apply ordered per-account locks with atomic JDBC transactions (`commit` / `rollback`), and run thorough boundary tests. |
| **Schedule Delays Before Final Submission:** Tight deadlines between implementation, full QA execution, and final presentation. | **Medium** | Prioritize core banking flows first (Authentication, Accounts, Deposit/Withdraw/Transfer), track tasks daily, and execute testing in parallel with feature completion. |
