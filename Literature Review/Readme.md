## 2. Literature Review

# Banking Transaction System & Software Testing Project

A comprehensive software engineering project combining a secure **Banking Transaction System** built with **Java & Spring Boot** alongside automated **UI Testing** (Selenium) and **API Testing** (Postman) suites.

---

## 📋 Table of Contents
- [Overview](#overview)
- [Core Banking Features & Security](#core-banking-features--security)
- [Software Testing Suites](#software-testing-suites)
  - [UI Automation Testing (Selenium)](#1-ui-automation-testing-selenium)
  - [API Testing (Postman)](#2-api-testing-postman)
- [Tech Stack](#tech-stack)
- [References](#references)

---

## 📖 Overview
Modern banking systems require high accuracy, strict security, and reliable transaction processing. This project focuses on building a structured banking backend using object-oriented principles while ensuring software quality through multi-layered testing strategies covering both User Interfaces and RESTful APIs[cite: 1, 2, 3].

---

## 🏦 Core Banking Features & Security

### Core Functionalities
- **Account Management:** Creation and management of customer accounts[cite: 1].
- **Transaction Processing:** Accurate handling of deposits, withdrawals, and fund transfers[cite: 1].
- **Balance & History:** Real-time balance inquiries and consistent transaction records[cite: 1].

### Security Mechanisms
To safeguard sensitive financial data and prevent unauthorized access, the system incorporates essential security controls:
- **Password Encryption:** Passwords are never stored in plain text; secure hashing algorithms with unique salts are enforced[cite: 2].
- **Account Lockout Policy:** Temporary account restriction after a predefined number of consecutive failed login attempts to mitigate brute-force attacks[cite: 2].
- **Transaction Auditing & Logging:** Comprehensive audit logs recording successful/failed logins, deposits, withdrawals, and transfers for accountability and incident investigation[cite: 2].
- **Access Control:** Role and user-based authorization ensuring users only access permitted accounts and operations[cite: 2].

---

## 🧪 Software Testing Suites

### 1. UI Automation Testing (Selenium)
Automated end-to-end functional testing implemented for the **DemoBlaze** e-commerce platform using **Java**, **Selenium WebDriver**, and **TestNG**[cite: 3, 4].
- **Design Pattern:** Built using the **Page Object Model (POM)** to separate page elements/actions from test logic for better maintainability[cite: 4].
- **Test Execution:** Managed via TestNG annotations and XML test suites[cite: 4].
- **Reporting:** Integrated with **Extent Reports** to generate detailed HTML execution reports with logs and failure screenshots[cite: 4].
- **Test Coverage:** User authentication, product browsing, shopping cart operations, and checkout flows[cite: 4].

### 2. API Testing (Postman)
Comprehensive REST API validation conducted on the **Trello API**, comprising **59 API requests** covering both positive and negative test scenarios[cite: 4, 5].
- **Automated Assertions:** JavaScript test scripts validating HTTP status codes, response payloads, and expected behaviors[cite: 4].
- **Test Organization:** Utilizes environment/collection variables and the Postman Collection Runner[cite: 4].
- **Test Coverage:**
  1. **Board Management:** Creating, retrieving, updating, deleting boards, and handling invalid requests[cite: 5].
  2. **List Management:** Creating, retrieving, updating, archiving lists, and testing negative inputs[cite: 5].
  3. **Card Management:** Creating, retrieving, updating, moving cards between lists, deleting cards, and validating error handling[cite: 5].

---

## 🛠️ Tech Stack
- **Backend Development:** Java (SE 21), Spring Boot[cite: 2, 3, 6]
- **UI Automation:** Selenium WebDriver, TestNG, Extent Reports[cite: 3, 4]
- **API Testing:** Postman, JavaScript (Test Scripts)[cite: 4]

---

### References

- **[1]** World Bank. (2021). *Egypt Digital Economy Country Assessment*. World Bank Group. <https://thedocs.worldbank.org/en/doc/b7a35868206ace761909f9bd2daa1f91-0200022021/original/Digital-Economy-Country-Assessment-May-26-Final.pdf>
- **[2]** Oracle. *The Java Language Specification, Java SE 21 Edition*. <https://docs.oracle.com/javase/specs/jls/se21/html/>
- **[3]** Spring. *Spring Boot Reference Documentation*. <https://docs.spring.io/spring-boot/reference/>
- **[4]** Selenium Project. *Selenium WebDriver Documentation*. <https://www.selenium.dev/documentation/webdriver/>
- **[5]** Postman. *Write Scripts to Test API Response Data*. <https://learning.postman.com/docs/tests-and-scripts/write-scripts/test-scripts/>
- **[6]** Kanaker, H. (2023). Online Banking User Authentication Methods: A Systematic Literature Review. *IEEE Access*. <https://doi.org/10.1109/ACCESS.2023.3346045>
- **[7]** Federal Financial Institutions Examination Council (FFIEC). (2021). *Authentication and Access to Financial Institution Services and Systems*. Official guidance.
- **[8]** Secure Online Banking Authentication System Using Time Bound Password. (2024). *2024 IEEE International Conference on Computing, Power and Communication Technologies*. <https://doi.org/10.1109/IC2PCT60090.2024.10486295>
