package com.demo.payment.gateway.exception;

public class AcquiringBank4xxErrorException extends RuntimeException {

    public AcquiringBank4xxErrorException(String message) {
        super(message);
    }
}
