# Entity-Relationship Diagram (BankDB)

```mermaid
erDiagram
    CUSTOMERS {
        INT id PK "IDENTITY(1,1)"
        NVARCHAR(100) name "NOT NULL"
        NVARCHAR(20) phone "NOT NULL"
    }

    ACCOUNTS {
        NVARCHAR(20) account_number PK
        INT customer_id FK "REFERENCES customers(id)"
        NVARCHAR(100) owner "NOT NULL"
        NVARCHAR(20) type "SAVINGS | CHECKING"
        DECIMAL(18_2) balance "NOT NULL"
        DECIMAL(18_2) overdraft_limit "DEFAULT 0"
        DATETIME2 created_at "NOT NULL"
    }

    TRANSACTIONS {
        INT id PK "IDENTITY(1,1)"
        NVARCHAR(20) account_number FK "REFERENCES accounts(account_number)"
        NVARCHAR(20) type "DEPOSIT | WITHDRAW | TRANSFER"
        DECIMAL(18_2) amount "NOT NULL"
        NVARCHAR(20) target_account "NULLABLE"
        DATETIME2 date "NOT NULL (Indexed)"
    }

    USERS {
        INT id PK "IDENTITY(1,1)"
        NVARCHAR(50) username UK "NOT NULL"
        NVARCHAR(100) password_hash "BCrypt"
        NVARCHAR(20) role "ADMIN | CUSTOMER"
        INT customer_id FK "NULLABLE REFERENCES customers(id)"
        INT failed_attempts "DEFAULT 0"
        BIT locked "DEFAULT 0"
    }

    AUDIT_LOG {
        INT id PK "IDENTITY(1,1)"
        NVARCHAR(50) username
        NVARCHAR(50) action "NOT NULL"
        NVARCHAR(500) details
        NVARCHAR(20) account_number
        NVARCHAR(20) flag "NORMAL | SUSPICIOUS | FAILED"
        DATETIME2 timestamp "NOT NULL"
    }

    CUSTOMERS ||--o{ ACCOUNTS : "owns"
    CUSTOMERS ||--o| USERS : "linked_to"
    ACCOUNTS ||--o{ TRANSACTIONS : "records"
```
