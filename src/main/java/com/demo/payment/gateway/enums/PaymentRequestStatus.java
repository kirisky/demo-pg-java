package com.demo.payment.gateway.enums;


public enum PaymentRequestStatus {
    FAILED("Failed"),
    PROCESSING("Processing"),
    COMPLETED("Completed");
    private final String name;

    PaymentRequestStatus(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
