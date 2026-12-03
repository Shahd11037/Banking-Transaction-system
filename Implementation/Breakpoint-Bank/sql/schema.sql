-- =============================================================================
-- Banking System T-SQL Schema (Microsoft SQL Server)
-- Run manually in SQL Server Management Studio (against BankDB) or auto-loaded
-- by DBConnection at application startup.
-- =============================================================================

IF OBJECT_ID('dbo.customers', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.customers (
        id    INT IDENTITY(1,1) PRIMARY KEY,
        name  NVARCHAR(100) NOT NULL,
        phone NVARCHAR(20)  NOT NULL
    );
END;
GO

IF OBJECT_ID('dbo.accounts', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.accounts (
        account_number  NVARCHAR(20)   PRIMARY KEY,
        customer_id     INT            NOT NULL,
        owner           NVARCHAR(100)  NOT NULL,
        type            NVARCHAR(20)   NOT NULL,
        balance         DECIMAL(18, 2) NOT NULL,
        overdraft_limit DECIMAL(18, 2) NOT NULL CONSTRAINT df_accounts_overdraft DEFAULT (0),
        created_at      DATETIME2      NOT NULL CONSTRAINT df_accounts_created DEFAULT (SYSUTCDATETIME()),
        CONSTRAINT fk_accounts_customer FOREIGN KEY (customer_id) REFERENCES dbo.customers(id)
    );
END;
GO

IF OBJECT_ID('dbo.transactions', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.transactions (
        id             INT IDENTITY(1,1) PRIMARY KEY,
        account_number NVARCHAR(20)   NOT NULL,
        type           NVARCHAR(20)   NOT NULL,
        amount         DECIMAL(18, 2) NOT NULL,
        target_account NVARCHAR(20)   NULL,
        date           DATETIME2      NOT NULL,
        CONSTRAINT fk_transactions_account FOREIGN KEY (account_number) REFERENCES dbo.accounts(account_number)
    );
END;
GO

IF NOT EXISTS (
    SELECT 1
    FROM sys.indexes
    WHERE name = 'idx_transactions_account_date'
      AND object_id = OBJECT_ID('dbo.transactions')
)
BEGIN
    CREATE INDEX idx_transactions_account_date
        ON dbo.transactions(account_number, date);
END;
GO

IF OBJECT_ID('dbo.users', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.users (
        id              INT IDENTITY(1,1) PRIMARY KEY,
        username        NVARCHAR(50)  NOT NULL UNIQUE,
        password_hash   NVARCHAR(100) NOT NULL,
        role            NVARCHAR(20)  NOT NULL,
        customer_id     INT           NULL,
        failed_attempts INT           NOT NULL CONSTRAINT df_users_failed_attempts DEFAULT (0),
        locked          BIT           NOT NULL CONSTRAINT df_users_locked DEFAULT (0),
        CONSTRAINT fk_users_customer FOREIGN KEY (customer_id) REFERENCES dbo.customers(id)
    );
END;
GO

IF OBJECT_ID('dbo.claim_codes', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.claim_codes (
        code_hash     CHAR(64)      NOT NULL PRIMARY KEY,
        account_number NVARCHAR(20) NOT NULL,
        customer_id   INT           NOT NULL,
        expires_at    DATETIME2     NOT NULL,
        claimed_at    DATETIME2     NULL,
        CONSTRAINT fk_claim_codes_account FOREIGN KEY (account_number)
            REFERENCES dbo.accounts(account_number),
        CONSTRAINT fk_claim_codes_customer FOREIGN KEY (customer_id)
            REFERENCES dbo.customers(id)
    );
END;
GO

IF OBJECT_ID('dbo.audit_log', 'U') IS NULL
BEGIN
    CREATE TABLE dbo.audit_log (
        id             INT IDENTITY(1,1) PRIMARY KEY,
        username       NVARCHAR(50)  NULL,
        action         NVARCHAR(50)  NOT NULL,
        details        NVARCHAR(500) NULL,
        account_number NVARCHAR(20)  NULL,
        flag           NVARCHAR(20)  NULL,
        timestamp      DATETIME2     NOT NULL CONSTRAINT df_audit_timestamp DEFAULT (SYSUTCDATETIME())
    );
END;
GO
