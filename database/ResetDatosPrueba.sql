/*
=========================================================
Prueba Tecnica - Seguros Bolivar - Modulo 2
Script: ResetDatosPrueba.sql

IMPORTANTE: este script NO es parte de los scripts originales
del Modulo 1 (01_CreateDatabase.sql, 02_CreateTables.sql,
03_InsertData.sql). Es una utilidad NUEVA, creada para el
Modulo 2, para restaurar los datos semilla originales despues
de probar manualmente los endpoints de escritura (renovar,
cancelar, agregar riesgo) via Postman u otra herramienta.

No crea ni modifica tablas ni el esquema: solo borra las filas
actuales de las 4 tablas (respetando las llaves foraneas) y
vuelve a insertar exactamente los mismos datos de
03_InsertData.sql, reiniciando los contadores IDENTITY para que
los IDs vuelvan a 1, 2, 3... (los mismos que usa por defecto la
coleccion de Postman: polizaIndividualId=1, polizaColectivaId=2,
riesgoId=1).

Uso: ejecutar contra la base de datos bdSegurosBolivar ya
existente (por ejemplo desde SQL Server Management Studio o
sqlcmd), tantas veces como se necesite. Ver database/ResetDatosPrueba.md
para mas detalle.
=========================================================
*/

USE bdSegurosBolivar;
GO

/*=========================================================
BORRAR DATOS ACTUALES (hijos primero, por las llaves foraneas)
=========================================================*/
DELETE FROM dbo.EventoIntegracionCore;
DELETE FROM dbo.HistorialRenovacion;
DELETE FROM dbo.Riesgo;
DELETE FROM dbo.Poliza;
GO

/*=========================================================
REINICIAR CONTADORES IDENTITY
=========================================================*/
DBCC CHECKIDENT ('dbo.Poliza', RESEED, 0);
DBCC CHECKIDENT ('dbo.Riesgo', RESEED, 0);
DBCC CHECKIDENT ('dbo.HistorialRenovacion', RESEED, 0);
DBCC CHECKIDENT ('dbo.EventoIntegracionCore', RESEED, 0);
GO

/*=========================================================
POLIZAS (identico a 03_InsertData.sql)
=========================================================*/
INSERT INTO dbo.Poliza (Tipo, Tomador, Asegurado, Beneficiario, FechaInicioVigencia, FechaFinVigencia, ValorCanonMensual, ValorPrima, Estado)
VALUES ('INDIVIDUAL', 'Juan Pérez', 'Juan Pérez', 'María Pérez', '2026-01-01', '2026-12-31', 350000.00, 4200000.00, 'ACTIVA');

INSERT INTO dbo.Poliza (Tipo, Tomador, Asegurado, Beneficiario, FechaInicioVigencia, FechaFinVigencia, ValorCanonMensual, ValorPrima, Estado)
VALUES ('COLECTIVA', 'Empresa ABC S.A.S.', 'Empleados Empresa ABC', 'Empresa ABC S.A.S.', '2026-01-01', '2026-12-31', 1500000.00, 18000000.00, 'ACTIVA');

INSERT INTO dbo.Poliza (Tipo, Tomador, Asegurado, Beneficiario, FechaInicioVigencia, FechaFinVigencia, ValorCanonMensual, ValorPrima, Estado)
VALUES ('INDIVIDUAL', 'Carlos Rodríguez', 'Carlos Rodríguez', 'Ana Rodríguez', '2026-02-01', '2027-01-31', 420000.00, 5040000.00, 'RENOVADA');
GO

/*=========================================================
RIESGOS
=========================================================*/
INSERT INTO dbo.Riesgo (PolizaId, TipoRiesgo, Estado, FechaAlta, FechaCancelacion) VALUES (1,'Incendio','ACTIVO',GETDATE(),NULL);
INSERT INTO dbo.Riesgo (PolizaId, TipoRiesgo, Estado, FechaAlta, FechaCancelacion) VALUES (2,'Robo','ACTIVO',GETDATE(),NULL);
INSERT INTO dbo.Riesgo (PolizaId, TipoRiesgo, Estado, FechaAlta, FechaCancelacion) VALUES (2,'Responsabilidad Civil','ACTIVO',GETDATE(),NULL);
INSERT INTO dbo.Riesgo (PolizaId, TipoRiesgo, Estado, FechaAlta, FechaCancelacion) VALUES (2,'Daños Materiales','ACTIVO',GETDATE(),NULL);
INSERT INTO dbo.Riesgo (PolizaId, TipoRiesgo, Estado, FechaAlta, FechaCancelacion) VALUES (3,'Terremoto','ACTIVO',GETDATE(),NULL);
GO

/*=========================================================
HISTORIAL DE RENOVACIONES
=========================================================*/
INSERT INTO dbo.HistorialRenovacion (PolizaId, CanonAnterior, CanonNuevo, IpcAplicado, FechaRenovacion) VALUES (1, 330000.00, 350000.00, 6.50, GETDATE());
INSERT INTO dbo.HistorialRenovacion (PolizaId, CanonAnterior, CanonNuevo, IpcAplicado, FechaRenovacion) VALUES (2, 1450000.00, 1500000.00, 6.50, GETDATE());
INSERT INTO dbo.HistorialRenovacion (PolizaId, CanonAnterior, CanonNuevo, IpcAplicado, FechaRenovacion) VALUES (3, 390000.00, 420000.00, 7.10, GETDATE());
GO

/*=========================================================
EVENTOS DE INTEGRACION CORE
=========================================================*/
INSERT INTO dbo.EventoIntegracionCore (PolizaId, TipoEvento, EstadoEnvio, Intentos) VALUES (1, 'CREACION_POLIZA', 'ENVIADO', 1);
INSERT INTO dbo.EventoIntegracionCore (PolizaId, TipoEvento, EstadoEnvio, Intentos) VALUES (2, 'RENOVACION_POLIZA', 'PENDIENTE', 0);
INSERT INTO dbo.EventoIntegracionCore (PolizaId, TipoEvento, EstadoEnvio, Intentos) VALUES (3, 'ACTUALIZACION_POLIZA', 'FALLIDO', 3);
GO
