<div align="center">

<table>
  <tr>
    <td align="center" width="160">
      <img src="./Final%20Presentation%20%26%20Infographic/depi-logo.png" alt="DEPI Logo" width="110" />
    </td>
    <td align="center">
      <h1>🏦 Breakpoint Bank — Banking Transaction System</h1>
      <p><strong>A standalone banking application with a Console CLI, REST API, and Web Dashboard — planned, documented, implemented, and tested end to end.</strong></p>
      <p>🎓 <strong>DEPI · Digital Egypt Pioneers Initiative — Track: Software Testing</strong></p>
    </td>
    <td align="center" width="160">
      <img src="./Final%20Presentation%20%26%20Infographic/breakpoint-logo.png" alt="Breakpoint Bank Logo" width="110" />
    </td>
  </tr>
</table>

<br />

[![Live Demo](https://img.shields.io/badge/🚀%20LIVE%20DEMO-Railway-0B0D0E?style=for-the-badge&logo=railway&logoColor=white)](https://break-point-bank-production.up.railway.app/)
[![Automation Repo](https://img.shields.io/badge/🤖%20UI%20AUTOMATION%20REPO-GitHub-181717?style=for-the-badge&logo=github&logoColor=white)](https://github.com/Shahd11037/DemoBlazeAutomationTest)

<br />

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

</div>

---

![Breakpoint Bank Infographic](./Final%20Presentation%20%26%20Infographic/Breakpoint%20Bank%20Infographic.png)

---

## 📋 Table of Contents

- [📖 Project Overview](#-project-overview)
- [🚀 Live Demo & Quick Links](#-live-demo--quick-links)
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
- [🔐 Security & Data Integrity](#-security--data-integrity)
- [👥 Team](#-team)
- [📄 License](#-license)

---

## 📖 Project Overview

**Breakpoint Bank** is a standalone banking application built on a shared core architecture (**Model**, **Service**, and **Data Access** layers) connected to a **Microsoft SQL Server** database. The same core logic is exposed through three distinct interfaces:

| Interface | Description |
|-----------|-------------|
| 💻 **Console CLI** | Interactive menu-driven application for customers and administrators (launched with `--console`) |
| 🌐 **REST API** | Spring Boot RESTful API documented interactively with Swagger UI at `/swagger-ui.html` |
| 📊 **Web Dashboard** | Responsive Bootstrap + Chart.js front end served by Spring Boot on port `8080` |

**Core Objective:** Enable customers to manage Savings and Checking accounts and execute deposits, withdrawals, and atomic fund transfers reliably and securely, while empowering administrators to monitor activity via audit logs, unlock locked accounts, and run monthly interest and fee cycles.

This repository serves as the **complete project package**, tracing the full software lifecycle from initial planning to final delivery—with a dedicated `README.md` inside each phase directory.

---

## 🚀 Live Demo & Quick Links

| Resource | Link | Details |
|----------|------|---------|
| 🌐 **Web Dashboard (Live)** | [break-point-bank-production.up.railway.app](https://break-point-bank-production.up.railway.app/) | Deployed on Railway and publicly accessible |
| 🤖 **UI Automation Repo** | [github.com/Shahd11037/DemoBlazeAutomationTest](https://github.com/Shahd11037/DemoBlazeAutomationTest) | Standalone Selenium + TestNG (POM) test suite repository |

### Live Demo Access Guide

| Action | Instructions |
|--------|--------------|
| 🔑 **Sign In** | Log in using an existing username and password |
| 🆕 **Create Account** | Register a new profile with username, password, full name, and phone number |
| 🏦 **Claim Code** | Optional — enter only if an administrator pre-created an account on your behalf |

> ⚠️ **Note:** This is an educational demo environment. Please do not enter real personal or financial credentials.

---

## ✨ Key Features

### 👤 Customer Capabilities
- 🔑 **Secure Authentication:** Registration and login with automatic **account lockout after 3 consecutive failed attempts**.
- 🏧 **Account Management:** Open **Savings** and **Checking** accounts (Checking supports a configurable overdraft limit, default `1000`).
- 💸 **Financial Operations:** **Deposit**, **Withdraw**, and **atomic Transfers** backed by `BigDecimal` (scale `2`, `HALF_UP`) for exact monetary precision.
- 🛑 **Transaction Controls:** Daily outgoing limit per account (default `5000`, inclusive of transfers) and automatic fees on Checking withdrawals exceeding **5 free withdrawals/month**.
- 📜 **History & Analytics:** Filterable transaction history (by date range, type, and min/max amount) alongside real-time account statistics.
- 🧾 **Statement Exports:** Export account statements in **CSV**, **TXT**, and **PDF** formats, plus full transaction backups.
- 📈 **Interactive Dashboard:** Balance summary cards, filterable transaction logs, and monthly activity visualizations via Chart.js.

### 🛠️ Administrator Capabilities
- 📝 **Audit Monitoring:** Inspect system-wide activity and flagged events in the **audit log**.
- 🔓 **Account Recovery:** Unlock user accounts locked due to repeated failed login attempts.
- 💰 **Scheduled Cycles:** Trigger the **monthly interest** (default `3%` annual on Savings) and **account fees** batch process.
- 🏦 **Assisted Onboarding:** Provision bank accounts on behalf of customers using `ownerUsername`.

### 🕵️ System & DevOps
- 🚨 **Real-Time Fraud Detection:** Flags operations as `SUSPICIOUS` when an amount exceeds **5× the account's average**, when **more than 5 operations occur within 1 minute**, or when a configurable threshold is breached. Flagged transactions are **logged for review without blocking legitimate user flow**.
- 🗒️ **Comprehensive Auditing:** Every sensitive operation is persisted to the `audit_log` table.
- 🐳 **Containerized & CI-Ready:** Full Docker Compose orchestration and GitHub Actions CI pipeline (`mvn -B verify` with JaCoCo coverage enforcement).

---

## 🎯 Scope

| ✅ In Scope | ❌ Out of Scope |
|------------|----------------|
| User registration, authentication & lockout | Real payment gateways & inter-bank clearing |
| Savings and Checking account lifecycle | Multi-currency support |
| Deposit, Withdraw & atomic Transfers | Loans and credit card management |
| Filtering, statistics & CSV/TXT/PDF exports | Email or SMS notifications |
| Audit logging & suspicious activity detection | Persistent sessions across server restarts (in-memory tokens) |
| Admin controls (audit log, unlock, interest & fees) | |
| Console CLI, REST API, Web Dashboard & full QA suite | |

### User Classes

| Role | Privileges |
|------|------------|
| **Guest** | Register a new account and log in |
| **Customer** | Create own accounts, deposit, withdraw, transfer, view own history/statements, and export data (strictly isolated from other customers' accounts) |
| **Admin** | Full customer capabilities across all accounts, create accounts for customers, inspect audit logs, unlock users, and execute monthly interest/fee cycles |

---

## 🏛️ System Architecture

Breakpoint Bank implements an **N-Tier Layered Architecture**. The core modules (`model`, `service`, `dao`) have **zero Spring dependencies**, allowing `BankService` to power both the Console CLI and the REST API seamlessly.

