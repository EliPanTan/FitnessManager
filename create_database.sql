/* Изпълнете целия скрипт в SQL Server Management Studio (SSMS). */
IF DB_ID(N'FitnessDB') IS NULL
BEGIN
    CREATE DATABASE FitnessDB;
END;
GO

USE FitnessDB;
GO

IF OBJECT_ID(N'dbo.FitnessClients', N'U') IS NULL
BEGIN
    CREATE TABLE dbo.FitnessClients
    (
        ClientId       INT IDENTITY(1,1) NOT NULL PRIMARY KEY,
        FirstName      NVARCHAR(50) NOT NULL,
        LastName       NVARCHAR(50) NOT NULL,
        Phone          NVARCHAR(30) NULL,
        Email          NVARCHAR(100) NULL,
        MembershipType NVARCHAR(30) NOT NULL,
        StartDate      DATE NOT NULL,
        EndDate        DATE NOT NULL,
        Fee            DECIMAL(10,2) NOT NULL,
        CONSTRAINT CK_FitnessClients_Dates CHECK (EndDate >= StartDate),
        CONSTRAINT CK_FitnessClients_Fee CHECK (Fee >= 0)
    );
END;
GO

/* Примерни записи за първоначална проверка. Изпълняват се само при празна таблица. */
IF NOT EXISTS (SELECT 1 FROM dbo.FitnessClients)
BEGIN
    INSERT INTO dbo.FitnessClients
        (FirstName, LastName, Phone, Email, MembershipType, StartDate, EndDate, Fee)
    VALUES
        (N'Иван', N'Петров', N'0888123456', N'ivan@example.com', N'Месечен',
         '2026-12-01', '2026-12-31', 50.00),
        (N'Мария', N'Иванова', N'0888765432', N'maria@example.com', N'Тримесечен',
         '2026-11-15', '2027-02-14', 135.00);
END;
GO
