## 2. Literature Review

<div align="center">

# 🏦 Banking Transaction System & Software Testing Suite

**Enterprise-Grade Banking Backend Architecture paired with Automated UI & API Quality Assurance**

![Java](https://img.shields.io/badge/Java-SE%2021-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.x-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Selenium](https://img.shields.io/badge/Selenium-WebDriver-43B02A?style=for-the-badge&logo=selenium&logoColor=white)
![TestNG](https://img.shields.io/badge/TestNG-Framework-FF6C37?style=for-the-badge&logo=testinglibrary&logoColor=white)
![Postman](https://img.shields.io/badge/Postman-API%20Testing-FF6C37?style=for-the-badge&logo=postman&logoColor=white)

</div>

---

## 📋 Table of Contents

- [📖 Project Overview](#-project-overview)
- [🏛️ Banking System Architecture & Priorities](#️-banking-system-architecture--priorities)
- [🔐 Security Engineering & Controls](#-security-engineering--controls)
- [⚙️ Technology Stack](#️-technology-stack)
- [🧪 Software Quality Assurance & Testing Suites](#-software-quality-assurance--testing-suites)
  - [1. UI Automation Testing (Selenium & TestNG)](#1-ui-automation-testing-selenium--testng)
  - [2. API Functional & Negative Testing (Postman)](#2-api-functional--negative-testing-postman)
- [📊 Summary Matrix](#-summary-matrix)
-  [📚 References](#-references)

---

## 📖 Project Overview

Modern financial platforms have transitioned from traditional branch-based operations to digital ecosystems where customers manage their finances seamlessly online. While simplified banking applications focus on essential daily operations rather than sprawling commercial suites, they still demand uncompromising **transaction accuracy**, **data integrity**, and **system security**.

This repository encapsulates both the architectural blueprint of a **Banking Transaction System** built with **Java & Spring Boot** and a dual-layered **Software Testing Suite** verifying end-to-end user interfaces and RESTful APIs:

- **Core Banking Operations:** Account management, real-time balance inquiries, deposits, withdrawals, fund transfers, and auditable transaction histories.
- **Digital Financial Inclusion Context:** Aligned with modern digital transformation goals (such as expanding digital payments, electronic identification, data protection, and open banking standards).

---

## 🏛️ Banking System Architecture & Priorities

Every transaction pipeline in the system is engineered around five non-negotiable operational pillars:

| Priority Pillar | Engineering Objective |
| :--- | :--- |
| **🎯 Accurate Processing** | Guaranteed precision during deposit, withdrawal, and fund transfer execution. |
| **⚖️ Reliable Balance Management** | Consistent state synchronization and real-time account balance updates. |
| **🛡️ Secure Customer Access** | Strict protection of sensitive customer profiles and financial records. |
| **📜 Consistent Transaction Records** | Immutable, chronological logging of all financial activities. |
| **💬 Clear Result Communication** | Transparent status feedback and confirmation for every user operation. |

---

## 🔐 Security Engineering & Controls

Because banking applications handle sensitive customer credentials and financial assets, defense-in-depth mechanisms are enforced to uphold **Confidentiality, Integrity, and Accountability**:

- **🔑 Password Encryption & Salting**
  - User credentials are **never** stored in plain text.
  - Enforces cryptographic password hashing algorithms combined with unique per-user salts to neutralize credential-stuffing and rainbow-table attacks.
- **🚫 Account Lockout Policy**
  - Automatically restricts or temporarily locks accounts after a predefined threshold of consecutive failed login attempts, mitigating brute-force intrusion attempts.
- **🕵️ Transaction Auditing & Logging**
  - Captures detailed audit trails across all critical events—including successful/failed authentication attempts, deposits, withdrawals, and transfers—enabling anomaly detection and forensic incident investigation.
- **🛂 Granular Access Control**
  - Enforces strict authorization boundaries ensuring authenticated users can only inspect and operate on accounts explicitly permitted to them.

---

## ⚙️ Technology Stack

| Layer / Domain | Technology | Architectural Role |
| :--- | :--- | :--- |
| **Core Language** | **Java (SE 21)** | Provides strong typing, extensive standard libraries, JVM cross-platform portability, and core OOP principles (**Encapsulation, Inheritance, Abstraction, Polymorphism**) to model banking entities cleanly. |
| **Backend Framework** | **Spring Boot** | Accelerates RESTful API and backend service development via auto-configuration, starter dependency management, embedded web servers, and modular database integration. |
| **UI Automation** | **Selenium WebDriver + TestNG** | Automates real browser interactions in Java using structured test suites and lifecycle annotations. |
| **Test Reporting** | **Extent Reports** | Generates interactive HTML execution dashboards featuring step logs, pass/fail metrics, and failure screenshots. |
| **API Testing** | **Postman + JavaScript** | Executes automated REST API test collections with dynamic variables and JavaScript response assertions. |

---

## 🧪 Software Quality Assurance & Testing Suites

In financial systems, a single defect can corrupt account balances or transaction ledgers. Quality assurance is enforced across both the **User Interface (UI)** and **Application Programming Interface (API)** layers.

### 1. UI Automation Testing (Selenium & TestNG)

End-to-end browser automation was engineered and validated against the **DemoBlaze** e-commerce platform using **Java**, **Selenium WebDriver**, and **TestNG**.

- **Design Pattern — Page Object Model (POM):** Decouples web element locators and page actions from test scripts, maximizing code reusability and simplifying maintenance.
- **Execution Architecture:** Organized via **TestNG annotations** and orchestrated through a centralized **TestNG XML Suite** to run multi-class regression runs seamlessly.
- **Rich Diagnostics:** Integrated **Extent Reports** to produce detailed HTML reports containing execution logs, test statuses, and automatic screenshots upon test failure.
- **Automated Test Coverage:**
  - ✅ User Authentication (Registration & Login flows)
  - ✅ Product Catalog Browsing & Navigation
  - ✅ Shopping Cart Operations (Add / Remove items)
  - ✅ End-to-End Checkout Workflows

### 2. API Functional & Negative Testing (Postman)

Comprehensive API verification was executed against the **Trello REST API**, comprising **59 distinct API requests** covering both **positive** (happy-path) and **negative** (error-handling) scenarios.

- **Automated Assertions:** Custom **JavaScript test scripts** validate HTTP status codes, JSON response structures, headers, and business logic rules.
- **Scalable Execution:** Leverages **Environment & Collection Variables** alongside the **Postman Collection Runner** for automated batch execution across `GET`, `POST`, `PUT`, `PATCH`, and `DELETE` endpoints.
- **Functional Test Breakdown (59 Requests):**

| Module | Covered Operations & Validation Scope |
| :--- | :--- |
| **1. Board Management** | Creating boards, retrieving board metadata, updating board properties, deleting boards, and validating unauthorized/invalid request payloads. |
| **2. List Management** | Creating lists within boards, querying list details, updating list attributes, archiving/managing lists, and testing malformed inputs. |
| **3. Card Management** | Creating cards inside lists, retrieving card data, updating card details, moving cards across lists, deleting cards, and verifying negative edge cases. |

---

## 📊 Summary Matrix

```text
+-----------------------------------------------------------------------------------+
|                        END-TO-END ENGINEERING & QA ECOSYSTEM                      |
+-----------------------------------+-----------------------------------------------+
|  BACKEND DEVELOPMENT              |  QUALITY ASSURANCE & TEST AUTOMATION          |
|  • Java SE 21 (OOP & JVM)         |  • Selenium WebDriver + Java + TestNG (POM)   |
|  • Spring Boot REST APIs          |  • Extent Reports (HTML Logs & Screenshots)   |
|  • Salted Hashing & Lockout       |  • Postman (59 Trello API Requests + JS Tests)|
|  • Audit Logs & Access Control    |  • Positive & Negative Scenario Coverage      |
+-----------------------------------+-----------------------------------------------+
---

---

## 📚 References

1. **World Bank (2021).** *Egypt Digital Economy Country Assessment*. World Bank Group. [View PDF](https://thedocs.worldbank.org/en/doc/b7a35868206ace761909f9bd2daa1f91-0200022021/original/Digital-Economy-Country-Assessment-May-26-Final.pdf)
2. **Oracle.** *The Java Language Specification, Java SE 21 Edition*. [Documentation](https://docs.oracle.com/javase/specs/jls/se21/html/)
3. **Spring.** *Spring Boot Reference Documentation*. [Documentation](https://docs.spring.io/spring-boot/reference/)
4. **Selenium Project.** *Selenium WebDriver Documentation*. [Documentation](https://www.selenium.dev/documentation/webdriver/)
5. **Postman.** *Write Scripts to Test API Response Data*. [Documentation](https://learning.postman.com/docs/tests-and-scripts/write-scripts/test-scripts/)
6. **Kanaker, H. (2023).** *Online Banking User Authentication Methods: A Systematic Literature Review*. IEEE Access. [DOI Link](https://doi.org/10.1109/ACCESS.2023.3346045)
7. **Federal Financial Institutions Examination Council (FFIEC) (2021).** *Authentication and Access to Financial Institution Services and Systems*. Official guidance.
8. **IEEE (2024).** *Secure Online Banking Authentication System Using Time Bound Password*. 2024 IEEE International Conference on Computing, Power and Communication Technologies. [DOI Link](https://doi.org/10.1109/IC2PCT60090.2024.10486295)
```[cite: 6]
