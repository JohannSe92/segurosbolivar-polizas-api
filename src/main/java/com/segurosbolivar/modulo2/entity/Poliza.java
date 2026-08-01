package com.segurosbolivar.modulo2.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Mapea la tabla dbo.Poliza creada por el Modulo 1 (02_CreateTables.sql).
 * No incluye la columna Version (ROWVERSION): es un tipo binario auto-generado
 * y especifico de SQL Server; mapearlo como @Version con Hibernate requiere una
 * estrategia dependiente del motor (@Generated) que no aporta valor a los 6
 * endpoints de esta prueba. Queda documentado en el README como decision tecnica
 * y como punto de ajuste en una eventual migracion a Oracle.
 */
@Entity
@Table(name = "Poliza")
public class Poliza {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // SQL Server IDENTITY -> en Oracle seria SEQUENCE
    @Column(name = "Id")
    private Integer id;

    @Enumerated(EnumType.STRING)
    @Column(name = "Tipo", nullable = false, length = 20)
    private TipoPoliza tipo;

    @Column(name = "Tomador", nullable = false, length = 150)
    private String tomador;

    @Column(name = "Asegurado", nullable = false, length = 150)
    private String asegurado;

    @Column(name = "Beneficiario", nullable = false, length = 150)
    private String beneficiario;

    @Column(name = "FechaInicioVigencia", nullable = false)
    private LocalDate fechaInicioVigencia;

    @Column(name = "FechaFinVigencia", nullable = false)
    private LocalDate fechaFinVigencia;

    @Column(name = "ValorCanonMensual", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorCanonMensual;

    @Column(name = "ValorPrima", nullable = false, precision = 18, scale = 2)
    private BigDecimal valorPrima;

    @Enumerated(EnumType.STRING)
    @Column(name = "Estado", nullable = false, length = 20)
    private EstadoPoliza estado;

    public Poliza() {
    }

    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public TipoPoliza getTipo() {
        return tipo;
    }

    public void setTipo(TipoPoliza tipo) {
        this.tipo = tipo;
    }

    public String getTomador() {
        return tomador;
    }

    public void setTomador(String tomador) {
        this.tomador = tomador;
    }

    public String getAsegurado() {
        return asegurado;
    }

    public void setAsegurado(String asegurado) {
        this.asegurado = asegurado;
    }

    public String getBeneficiario() {
        return beneficiario;
    }

    public void setBeneficiario(String beneficiario) {
        this.beneficiario = beneficiario;
    }

    public LocalDate getFechaInicioVigencia() {
        return fechaInicioVigencia;
    }

    public void setFechaInicioVigencia(LocalDate fechaInicioVigencia) {
        this.fechaInicioVigencia = fechaInicioVigencia;
    }

    public LocalDate getFechaFinVigencia() {
        return fechaFinVigencia;
    }

    public void setFechaFinVigencia(LocalDate fechaFinVigencia) {
        this.fechaFinVigencia = fechaFinVigencia;
    }

    public BigDecimal getValorCanonMensual() {
        return valorCanonMensual;
    }

    public void setValorCanonMensual(BigDecimal valorCanonMensual) {
        this.valorCanonMensual = valorCanonMensual;
    }

    public BigDecimal getValorPrima() {
        return valorPrima;
    }

    public void setValorPrima(BigDecimal valorPrima) {
        this.valorPrima = valorPrima;
    }

    public EstadoPoliza getEstado() {
        return estado;
    }

    public void setEstado(EstadoPoliza estado) {
        this.estado = estado;
    }
}
