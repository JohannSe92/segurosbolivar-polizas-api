package com.segurosbolivar.modulo2.exception;

/**
 * Violacion de una regla de negocio del dominio (ej. renovar una poliza
 * cancelada). El payload de la peticion es sintacticamente valido pero la
 * operacion es incompatible con el estado actual del recurso -> HTTP 409.
 */
public class BusinessRuleException extends RuntimeException {

    public BusinessRuleException(String message) {
        super(message);
    }
}
