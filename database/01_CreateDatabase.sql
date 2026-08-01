/*
=========================================================
 Prueba Técnica - Seguros Bolívar
 Script: 01_CreateDatabase.sql
 Descripción: Creación de la base de datos
 Nombre: Johann Sebastian Rojas Higuera
=========================================================
*/

IF DB_ID('bdSegurosBolivar') IS NULL
BEGIN
    CREATE DATABASE bdSegurosBolivar;
END
GO

USE bdSegurosBolivar;
GO