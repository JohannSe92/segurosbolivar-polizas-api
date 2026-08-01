/*
=========================================================
Prueba Técnica - Seguros Bolívar
Script: 03_InsertData.sql
Autor: Johann Sebastian Rojas Higuera

Descripción:
Carga de datos iniciales para pruebas de la API.
=========================================================
*/
USE bdSegurosBolivar;
GO
/*=========================================================
POLIZAS
=========================================================*/
INSERT INTO dbo.Poliza
(
    Tipo,
    Tomador,
    Asegurado,
    Beneficiario,
    FechaInicioVigencia,
    FechaFinVigencia,
    ValorCanonMensual,
    ValorPrima,
    Estado
)
VALUES
(
    'INDIVIDUAL',
    'Juan Pérez',
    'Juan Pérez',
    'María Pérez',
    '2026-01-01',
    '2026-12-31',
    350000.00,
    4200000.00,
    'ACTIVA'
);

INSERT INTO dbo.Poliza
(
    Tipo,
    Tomador,
    Asegurado,
    Beneficiario,
    FechaInicioVigencia,
    FechaFinVigencia,
    ValorCanonMensual,
    ValorPrima,
    Estado
)
VALUES
(
    'COLECTIVA',
    'Empresa ABC S.A.S.',
    'Empleados Empresa ABC',
    'Empresa ABC S.A.S.',
    '2026-01-01',
    '2026-12-31',
    1500000.00,
    18000000.00,
    'ACTIVA'
);

INSERT INTO dbo.Poliza
(
    Tipo,
    Tomador,
    Asegurado,
    Beneficiario,
    FechaInicioVigencia,
    FechaFinVigencia,
    ValorCanonMensual,
    ValorPrima,
    Estado
)
VALUES
(
    'INDIVIDUAL',
    'Carlos Rodríguez',
    'Carlos Rodríguez',
    'Ana Rodríguez',
    '2026-02-01',
    '2027-01-31',
    420000.00,
    5040000.00,
    'RENOVADA'
);

GO

/*=========================================================
RIESGOS
=========================================================*/
INSERT INTO dbo.Riesgo
(
    PolizaId,
    TipoRiesgo,
    Estado,
    FechaAlta,
    FechaCancelacion
)
VALUES
(1,'Incendio','ACTIVO',GETDATE(),NULL);

INSERT INTO dbo.Riesgo
(
    PolizaId,
    TipoRiesgo,
    Estado,
    FechaAlta,
    FechaCancelacion
)
VALUES
(2,'Robo','ACTIVO',GETDATE(),NULL);

INSERT INTO dbo.Riesgo
(
    PolizaId,
    TipoRiesgo,
    Estado,
    FechaAlta,
    FechaCancelacion
)
VALUES
(2,'Responsabilidad Civil','ACTIVO',GETDATE(),NULL);

INSERT INTO dbo.Riesgo
(
    PolizaId,
    TipoRiesgo,
    Estado,
    FechaAlta,
    FechaCancelacion
)
VALUES
(2,'Daños Materiales','ACTIVO',GETDATE(),NULL);

INSERT INTO dbo.Riesgo
(
    PolizaId,
    TipoRiesgo,
    Estado,
    FechaAlta,
    FechaCancelacion
)
VALUES
(3,'Terremoto','ACTIVO',GETDATE(),NULL);

GO

/*=========================================================
HISTORIAL DE RENOVACIONES
=========================================================*/

INSERT INTO dbo.HistorialRenovacion
(
    PolizaId,
    CanonAnterior,
    CanonNuevo,
    IpcAplicado,
    FechaRenovacion
)
VALUES
(
    1,
    330000.00,
    350000.00,
    6.50,
    GETDATE()
);

INSERT INTO dbo.HistorialRenovacion
(
    PolizaId,
    CanonAnterior,
    CanonNuevo,
    IpcAplicado,
    FechaRenovacion
)
VALUES
(
    2,
    1450000.00,
    1500000.00,
    6.50,
    GETDATE()
);

INSERT INTO dbo.HistorialRenovacion
(
    PolizaId,
    CanonAnterior,
    CanonNuevo,
    IpcAplicado,
    FechaRenovacion
)
VALUES
(
    3,
    390000.00,
    420000.00,
    7.10,
    GETDATE()
);

GO

/*=========================================================
EVENTOS DE INTEGRACIÓN CORE
=========================================================*/

INSERT INTO dbo.EventoIntegracionCore
(
    PolizaId,
    TipoEvento,
    EstadoEnvio,
    Intentos
)
VALUES
(
    1,
    'CREACION_POLIZA',
    'ENVIADO',
    1
);

INSERT INTO dbo.EventoIntegracionCore
(
    PolizaId,
    TipoEvento,
    EstadoEnvio,
    Intentos
)
VALUES
(
    2,
    'RENOVACION_POLIZA',
    'PENDIENTE',
    0
);

INSERT INTO dbo.EventoIntegracionCore
(
    PolizaId,
    TipoEvento,
    EstadoEnvio,
    Intentos
)
VALUES
(
    3,
    'ACTUALIZACION_POLIZA',
    'FALLIDO',
    3
);
GO