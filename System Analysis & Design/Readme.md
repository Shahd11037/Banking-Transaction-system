🏦 Nexus Bank — System Analysis & Design

Welcome to the System Analysis & Design documentation for the Bank Transaction System (Nexus Bank). This directory contains the architectural blueprints, database schemas, object-oriented models, and functional requirements that power the application.

📄 Full Documentation: System Analysis & Design.pdf

📑 Table of Contents

System Overview

Use Case Diagram

Class Diagram & Design Patterns

Entity Relationship Diagram (ERD)

System Architecture

🎯 System Overview

The Bank Transaction System is a secure, multi-layered banking application designed to handle customer accounts, financial transactions, fraud detection, and administrative auditing. It supports both a RESTful API and a Console CLI, backed by a SQL Server relational database (BankDB).

🎭 1. Use Case Diagram

The Use Case Diagram defines the interactions between the three primary actors and the system boundaries:

Actors & Capabilities

👤 Guest:

Register: Create a new customer profile and login credentials.

Login: Authenticate into the system («extend» Lock User After 3 Failed Logins).

💳 Customer (Inherits from Guest):

Account Management: Open Account (Savings/Checking), View Accounts, View Account Details, View Account Statistics.

Statements & History: View Transaction History, Download PDF Statement.

Core Banking Operations:

Deposit («extend» Raise Fraud Alert)

Withdraw («extend» Raise Fraud Alert)

Transfer Money («include» Check Daily Limit, «extend» Raise Fraud Alert)

Logout: Terminate the active session.

🛡️ Admin:

User & Account Control: Open Account for Customer, Unlock User, View Active Account Information.

Financial Operations: Apply Monthly Interest and Fees.

Monitoring & Analytics: View Admin Dashboard, View Total Deposits, View Total Withdrawals, View Cash Flow Chart, View Financial Summary.

Auditing & Logs: View Audit Log, View All Transactions, Filter Transactions by Type and Date.

🧩 2. Class Diagram & Design Patterns

The object-oriented design enforces clean separation of concerns, strong encapsulation, and leverages industry-standard Design Patterns:

Key Design Patterns Implemented

Strategy Pattern (FeeInterestStrategy): Dynamically calculates monthly adjustments based on account type:

SavingsInterestStrategy: Applies monthly interest rates to SavingsAccount.

CheckingFeeStrategy: Calculates monthly maintenance/overdraft fees for CheckingAccount.

Factory Pattern (AccountFactory): Encapsulates the instantiation logic for creating SavingsAccount and CheckingAccount objects.

DAO Pattern (Data Access Objects): Decouples business logic from JDBC persistence (AccountDAO, CustomerDAO, UserDAO, TransactionDAO, AuditLogDAO).

Core Domain Models

User & Role (ADMIN, CUSTOMER): Manages authentication state, password hashes, failed login attempts, and lock status.

Customer: Holds personal details (id, name, phone) and owns one or more Account instances (1..*).

Account (Abstract): Base class containing accountNumber, balance, owner, createdAt, and adjustmentStrategy. Extended by SavingsAccount and CheckingAccount (which adds overdraftLimit and monthlyWithdrawalCount).

Transaction & TransactionType (DEPOSIT, WITHDRAW, TRANSFER): Records financial movements between source and target accounts.

AuditLog: Tracks security-sensitive actions, flags, and timestamps.

🗄️ 3. Entity Relationship Diagram (ERD)

The relational schema in SQL Server (BankDB) consists of 5 core tables:

erDiagram
    customers ||--o| users : "has login"
    customers ||--o{ accounts : "owns"
    accounts ||--o{ transactions : "has"
    users ||--o{ audit_log : "logged (logical)"
    accounts ||--o{ audit_log : "referenced (logical)"

    customers {
        int id PK
        nvarchar name
        nvarchar phone
    }
    users {
        int id PK
        nvarchar username
        nvarchar password_hash
        nvarchar role
        int customer_id FK "NULL"
        int failed_attempts
        bit locked
    }
    accounts {
        nvarchar account_number PK
        int customer_id FK
        nvarchar owner
        nvarchar type
        decimal balance
        decimal overdraft_limit
        datetime2 created_at
    }
    transactions {
        int id PK
        nvarchar account_number FK
        nvarchar type
        decimal amount
        nvarchar target_account "NULL"
        datetime2 date
    }
    audit_log {
        int id PK
        nvarchar username "Logical Ref"
        nvarchar action
        nvarchar details
        nvarchar account_number "Logical Ref (NULL)"
        nvarchar flag
        datetime2 timestamp
    }


Note: In audit_log, username and account_number act as logical references (without strict foreign key constraints) to preserve historical audit trails even if user or account records are modified.

🏗️ 4. System Architecture

The application follows a Layered N-Tier Architecture supporting dual entry points (REST API & Console CLI):

flowchart TD
    Client["🌐 REST Client"] --> Security["🔒 Security Layer<br/>(TokenAuthFilter)"]
    Security --> Controllers["🎮 Presentation Layer (Controllers)<br/>AuthController | AccountController | TransactionController | AdminController"]
    Controllers -.->|errors| ExHandler["⚠️ GlobalExceptionHandler"]
    
    CLI["💻 Console CLI"] --> Services
    Controllers --> Services["⚙️ Business Layer (Services)<br/>AuthService | BankService | AuditService | FraudDetectionService | ExportService"]
    
    Services -.->|PDF Generation| OpenPDF["📄 OpenPDF Library"]
    Services --> DAOs["💾 Data Access Layer (DAOs)<br/>AccountDAO | CustomerDAO | UserDAO | TransactionDAO | AuditLogDAO"]
    
    DAOs --> JDBC["🔌 DBConnection (JDBC)"]
    JDBC --> DB[("🗄️ SQL Server (BankDB)")]


Layer Breakdown

Entry Points & Security: Incoming HTTP requests from the REST Client pass through TokenAuthFilter for token validation before reaching the controllers. Alternatively, administrators or users can interact directly via the Console CLI.

Presentation Layer: Handles HTTP routing (AuthController, AccountController, TransactionController, AdminController), with centralized error handling managed by GlobalExceptionHandler.

Business Layer: Houses core domain logic (BankService, AuthService), real-time anomaly checks (FraudDetectionService), system auditing (AuditService), and PDF statement generation (ExportService integrated with OpenPDF).

Data Access & Persistence: Uses the DAO pattern over DBConnection (JDBC) to execute parameterized queries against SQL Server (BankDB).
