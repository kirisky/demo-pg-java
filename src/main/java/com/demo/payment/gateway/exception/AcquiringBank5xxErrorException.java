package com.demo.payment.gateway.exception;

public class AcquiringBank5xxErrorException extends RuntimeException {

    public AcquiringBank5xxErrorException(String message) {
        super(message);
    }
}
