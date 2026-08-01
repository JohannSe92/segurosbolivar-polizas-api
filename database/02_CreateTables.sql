/*
=========================================================
Prueba Técnica - Seguros Bolívar
Script: 02_CreateTables.sql
Autor: Johann Sebastian Rojas Higuera
Descripción:
Creación del modelo de datos correspondiente al
Módulo 1.
=========================================================
*/

USE bdSegurosBolivar;
GO

/*=========================================================
ELIMINAR TABLAS SI EXISTEN
=========================================================*/

IF OBJECT_ID('dbo.EventoIntegracionCore', 'U') IS NOT NULL
    DROP TABLE dbo.EventoIntegracionCore;
GO

IF OBJECT_ID('dbo.HistorialRenovacion', 'U') IS NOT NULL
    DROP TABLE dbo.HistorialRenovacion;
GO

IF OBJECT_ID('dbo.Riesgo', 'U') IS NOT NULL
    DROP TABLE dbo.Riesgo;
GO

IF OBJECT_ID('dbo.Poliza', 'U') IS NOT NULL
    DROP TABLE dbo.Poliza;
GO

/*=========================================================
TABLA: POLIZA
=========================================================*/

CREATE TABLE dbo.Poliza
(
    Id INT IDENTITY(1,1) PRIMARY KEY,

    Tipo VARCHAR(20) NOT NULL
        CHECK (Tipo IN ('INDIVIDUAL','COLECTIVA')),

    Tomador NVARCHAR(150) NOT NULL,

    Asegurado NVARCHAR(150) NOT NULL,

    Beneficiario NVARCHAR(150) NOT NULL,

    FechaInicioVigencia DATE NOT NULL,

    FechaFinVigencia DATE NOT NULL,

    ValorCanonMensual DECIMAL(18,2) NOT NULL,

    ValorPrima DECIMAL(18,2) NOT NULL,

    Estado VARCHAR(20) NOT NULL
        CHECK (Estado IN ('ACTIVA','RENOVADA','CANCELADA')),

    Version ROWVERSION
);
GO

/*=========================================================
TABLA: RIESGO
=========================================================*/

CREATE TABLE dbo.Riesgo
(
    Id INT IDENTITY(1,1) PRIMARY KEY,

    PolizaId INT NOT NULL,

    TipoRiesgo NVARCHAR(150) NOT NULL,

    Estado VARCHAR(20) NOT NULL
        CHECK (Estado IN ('ACTIVO','CANCELADO')),

    FechaAlta DATETIME NOT NULL,

    FechaCancelacion DATETIME NULL,

    CONSTRAINT FK_Riesgo_Poliza
        FOREIGN KEY (PolizaId)
        REFERENCES dbo.Poliza(Id)
);
GO

/*=========================================================
TABLA: HISTORIAL RENOVACION
=========================================================*/

CREATE TABLE dbo.HistorialRenovacion
(
    Id INT IDENTITY(1,1) PRIMARY KEY,

    PolizaId INT NOT NULL,

    CanonAnterior DECIMAL(18,2) NOT NULL,

    CanonNuevo DECIMAL(18,2) NOT NULL,

    IpcAplicado DECIMAL(5,2) NOT NULL,

    FechaRenovacion DATETIME NOT NULL,

    CONSTRAINT FK_Historial_Poliza
        FOREIGN KEY (PolizaId)
        REFERENCES dbo.Poliza(Id)
);
GO

/*=========================================================
TABLA: EVENTO INTEGRACION CORE
=========================================================*/

CREATE TABLE dbo.EventoIntegracionCore
(
    Id INT IDENTITY(1,1) PRIMARY KEY,

    PolizaId INT NOT NULL,

    TipoEvento VARCHAR(50) NOT NULL,

    EstadoEnvio VARCHAR(20) NOT NULL
        CHECK (EstadoEnvio IN ('PENDIENTE','ENVIADO','FALLIDO')),

    Intentos INT NOT NULL DEFAULT(0),

    CONSTRAINT FK_EventoCore_Poliza
        FOREIGN KEY (PolizaId)
        REFERENCES dbo.Poliza(Id)
);
GO

/*=========================================================
ÍNDICES RECOMENDADOS
=========================================================*/

CREATE INDEX IX_Riesgo_PolizaId
ON dbo.Riesgo(PolizaId);
GO

CREATE INDEX IX_HistorialRenovacion_PolizaId
ON dbo.HistorialRenovacion(PolizaId);
GO

CREATE INDEX IX_EventoIntegracionCore_PolizaId
ON dbo.EventoIntegracionCore(PolizaId);
GO