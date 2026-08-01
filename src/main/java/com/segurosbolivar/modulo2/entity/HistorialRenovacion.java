package com.segurosbolivar.modulo2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Mapea la tabla dbo.HistorialRenovacion. Cada renovacion exitosa (POST
 * /polizas/{id}/renovar) inserta un registro para trazabilidad, reutilizando
 * una tabla ya existente del modelo del Modulo 1.
 */
@Entity
@Table(name = "HistorialRenovacion")
public class HistorialRenovacion {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // SQL Server IDENTITY -> en Oracle seria SEQUENCE
    @Column(name = "Id")
    private Integer id;

    @Column(name = "PolizaId", nullable = false)
    private Integer polizaId;

    @Column(name = "CanonAnterior", nullable = false, precision = 18, scale = 2)
    private BigDecimal canonAnterior;

    @Column(name = "CanonNuevo", nullable = false, precision = 18, scale = 2)
    private BigDecimal canonNuevo;

    @Column(name = "IpcAplicado", nullable = false, precision = 5, scale = 2)
    private BigDecimal ipcAplicado;

    @Column(name = "FechaRenovacion", nullable = false)
    private LocalDateTime fechaRenovacion;

    public HistorialRenovacion() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getPolizaId() {
        return polizaId;
    }

    public void setPolizaId(Integer polizaId) {
        this.polizaId = polizaId;
    }

    public BigDecimal getCanonAnterior() {
        return canonAnterior;
    }

    public void setCanonAnterior(BigDecimal canonAnterior) {
        this.canonAnterior = canonAnterior;
    }

    public BigDecimal getCanonNuevo() {
        return canonNuevo;
    }

    public void setCanonNuevo(BigDecimal canonNuevo) {
        this.canonNuevo = canonNuevo;
    }

    public BigDecimal getIpcAplicado() {
        return ipcAplicado;
    }

    public void setIpcAplicado(BigDecimal ipcAplicado) {
        this.ipcAplicado = ipcAplicado;
    }

    public LocalDateTime getFechaRenovacion() {
        return fechaRenovacion;
    }

    public void setFechaRenovacion(LocalDateTime fechaRenovacion) {
        this.fechaRenovacion = fechaRenovacion;
    }
}
