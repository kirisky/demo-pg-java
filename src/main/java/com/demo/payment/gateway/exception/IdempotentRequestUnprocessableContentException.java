package com.demo.payment.gateway.exception;

public class IdempotentRequestUnprocessableContentException extends RuntimeException {

    public IdempotentRequestUnprocessableContentException(String message) {
        super(message);
    }
}
