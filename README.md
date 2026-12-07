<div align="center">

# 🏦 Breakpoint Bank — Banking Transaction System

**An enterprise-grade banking backend with a Console CLI, REST API, and Web Dashboard — fully documented, implemented, and tested end to end.**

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

![Test Cases](https://img.shields.io/badge/Test%20Cases-199-blue)
![Passed](https://img.shields.io/badge/Passed-190-brightgreen)
![Failed](https://img.shields.io/badge/Failed-9-red)
![Pass Rate](https://img.shields.io/badge/Pass%20Rate-95.5%25-purple)

</div>

---

## 📋 Table of Contents

- [📖 Project Overview](#-project-overview)
- [✨ Key Features](#-key-features)
- [🏛️ System Architecture](#️-system-architecture)
- [🧰 Technology Stack](#-technology-stack)
- [🗂️ Repository Structure](#️-repository-structure)
- [🔄 Project Lifecycle (SDLC)](#-project-lifecycle-sdlc)
- [🚀 Getting Started](#-getting-started)
- [🧪 Testing & Quality Assurance](#-testing--quality-assurance)
- [🔐 Security & Fraud Detection](#-security--fraud-detection)
- [👥 Team](#-team)
- [📄 License](#-license)

---

## 📖 Project Overview

**Breakpoint Bank** is a standalone banking application built on a shared core architecture (**Model**, **Service**, and **Data Access** layers) connected to a **Microsoft SQL Server** database (`BankDB`). The same business logic is exposed through three interfaces:

| Interface | Description |
|-----------|-------------|
| 💻 **Console CLI** | Interactive command-line application for account and transaction management |
| 🌐 **REST API** | Spring Boot 3 API documented with Swagger UI |
| 📊 **Web Dashboard** | Bootstrap + Chart.js front end for visual insights |

This repository is the **complete project package**: it covers every phase of the software lifecycle — from literature review and requirements gathering, through analysis, design, implementation, and testing, to the final presentation. Each folder contains its own `README.md` with full details for that phase.

> 🎓 Developed as the graduation project of the **DEPI (Digital Egypt Pioneers Initiative)** program.

---

## ✨ Key Features

- 🏧 **Secure account management** — create, view, update, and manage customer accounts
- 💸 **Transaction processing** — deposits, withdrawals, and transfers with full validation
- 🛑 **Daily transaction limit enforcement** — configurable limits per account
- 🕵️ **Automated fraud detection** — flags suspicious transaction patterns
- 📝 **Audit logging** — every critical action is recorded for traceability
- 🧾 **PDF statement generation** — downloadable account statements
- 📈 **Interactive web dashboard** — charts and summaries built with Chart.js
- 📚 **Swagger UI** — live, explorable REST API documentation
- 🐳 **Docker support** — one-command environment with Docker Compose
- ⚙️ **CI/CD ready** — GitHub Actions workflows included

---

## 🏛️ System Architecture

Breakpoint Bank follows an **N-Tier Layered Architecture** with a single shared core reused by all three interfaces:

```
┌─────────────────────────────────────────────────────────┐
│   Console CLI      │     REST API      │    Web UI      │   ← Presentation
├─────────────────────────────────────────────────────────┤
│                    Service Layer                        │   ← Business Logic
├─────────────────────────────────────────────────────────┤
│              DAO Layer (raw JDBC)                       │   ← Data Access
├─────────────────────────────────────────────────────────┤
│              Microsoft SQL Server (BankDB)              │   ← Persistence
└─────────────────────────────────────────────────────────┘
```

**Design patterns used:** `Factory` · `Strategy` · `DAO`

📐 Full diagrams (Architecture, Class, ERD, Use Case, Sequence) are available in:
- [`Requirements Gathering/`](./Requirements%20Gathering)
- [`System Analysis & Design/`](./System%20Analysis%20%26%20Design)

---

## 🧰 Technology Stack

| Category | Technologies |
|----------|--------------|
| **Language** | Java 17 |
| **Framework** | Spring Boot 3.x |
| **Database** | Microsoft SQL Server 2022 (raw JDBC) |
| **Build Tool** | Maven |
| **Front End** | Bootstrap, Chart.js |
| **API Docs** | Swagger UI |
| **Containerization** | Docker, Docker Compose |
| **Unit / Integration Testing** | JUnit 5, Mockito, MockMvc |
| **UI Automation** | Selenium WebDriver, TestNG |
| **API Testing** | Postman |
| **Project Tracking** | Jira |
| **CI/CD** | GitHub Actions |

---

## 🗂️ Repository Structure

```
Banking-Transaction-system/
│
├── 📁 Literature Review/
├── 📁 Project Planning & Management/
├── 📁 Requirements Gathering/
├── 📁 System Analysis & Design/
├── 📁 Implementation/
│   └── 📁 Breakpoint-Bank/
│       ├── .github/workflows/
│       ├── docs/
│       ├── sql/
│       ├── src/
│       ├── .env.example
│       ├── Dockerfile
│       ├── docker-compose.yml
│       └── pom.xml
├── 📁 Testing Reports/
├── 📁 Final Presentation & Infographic/
└── 📄 README.md
```

| # | Folder | What's Inside |
|---|--------|---------------|
| 1 | [📚 Literature Review](./Literature%20Review) | Research on banking system architecture, security controls, and the testing stack (Selenium, TestNG, Postman) |
| 2 | [📊 Project Planning & Management](./Project%20Planning%20%26%20Management) | Scope, objectives, team roles, timeline, tools, and risk mitigation plan |
| 3 | [📋 Requirements Gathering](./Requirements%20Gathering) | Software Requirements Specification (SRS), Use Case, Sequence, ERD, and Architecture diagrams |
| 4 | [📐 System Analysis & Design](./System%20Analysis%20%26%20Design) | Class diagram, ERD, architecture, use cases, and the full design document |
| 5 | [💻 Implementation](./Implementation/Breakpoint-Bank) | Complete source code, SQL scripts, Docker setup, CI workflows, and docs |
| 6 | [🧪 Testing Reports](./Testing%20Reports) | Manual, automation, and API testing reports (199 test cases) |
| 7 | [🎤 Final Presentation & Infographic](./Final%20Presentation%20%26%20Infographic) | Final presentation deck and project infographic (PDF + PNG) |

---

## 🔄 Project Lifecycle (SDLC)

```mermaid
flowchart LR
    A[📚 Literature Review] --> B[📊 Planning & Management]
    B --> C[📋 Requirements Gathering]
    C --> D[📐 Analysis & Design]
    D --> E[💻 Implementation]
    E --> F[🧪 Testing]
    F --> G[🎤 Final Presentation]
```

Each phase produced documented deliverables that feed directly into the next one, ensuring full traceability from requirement to test case.

---

## 🚀 Getting Started

> The full implementation guide lives in [`Implementation/Breakpoint-Bank/README.md`](./Implementation/Breakpoint-Bank). Below is a quick-start summary.

### ✅ Prerequisites

- Java 17+
- Maven 3.8+
- Docker & Docker Compose
- (Optional) Microsoft SQL Server 2022 if running without Docker

### 🐳 Run with Docker (recommended)

```bash
# 1. Clone the repository
git clone https://github.com/Shahd11037/Banking-Transaction-system.git
cd Banking-Transaction-system/Implementation/Breakpoint-Bank

# 2. Configure environment variables
cp .env.example .env
# then edit .env with your own values (DB password, etc.)

# 3. Build and start all services
docker compose up --build
```

### 🛠️ Run locally with Maven

```bash
cd Implementation/Breakpoint-Bank

# Build the project
mvn clean install

# Run the Spring Boot application
mvn spring-boot:run
```

> 🗄️ Database scripts are located in the [`sql/`](./Implementation/Breakpoint-Bank/sql) folder.

### 🌍 Live Demo

🔗 *Add your live demo link here.*

---

## 🧪 Testing & Quality Assurance

The system went through a full QA cycle combining **manual**, **automated UI**, **API**, and **unit/integration** testing.

| Metric | Result |
|--------|--------|
| 🧾 Total Test Cases | **199** |
| ✅ Passed | **190** |
| ❌ Failed | **9** |
| 📈 Pass Rate | **95.5%** |

| Testing Type | Tools |
|--------------|-------|
| Unit & Integration | JUnit 5, Mockito, MockMvc |
| UI Automation | Selenium WebDriver + TestNG |
| API Functional & Negative Testing | Postman |
| Defect Tracking | Jira |

📄 Detailed reports: [`Testing Reports/`](./Testing%20Reports) (available as `.pdf` and `.docx`).

---

## 🔐 Security & Fraud Detection

- 🔑 Secure authentication and controlled access to account operations
- 🛡️ Input validation on all layers to prevent invalid and malicious data
- 🧱 Parameterized JDBC queries to protect against SQL injection
- 🚨 Automated fraud detection rules for suspicious activity
- 🗒️ Audit trail of critical operations
- 🔒 Secrets managed via environment variables (`.env`), never committed to source control

---

## 👥 Team

| Name | Role |
|------|------|
| *Team member 1* | *Role* |
| *Team member 2* | *Role* |
| *Team member 3* | *Role* |

> ✏️ Fill in the team members and roles (see [`Project Planning & Management`](./Project%20Planning%20%26%20Management) for the full breakdown).

---

## 📄 License

This project was developed for educational purposes as part of the **DEPI** program. Add your preferred license here (e.g., MIT).

---

<div align="center">

⭐ If you found this project useful, consider giving it a star!

**Built with ❤️ by the Breakpoint Bank team**

</div>
