package com.demo.payment.gateway.exception;

public class IdempotentRequestConflictException extends RuntimeException {

    public IdempotentRequestConflictException(String message) {
        super(message);
    }
}
