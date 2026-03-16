package com.demo.payment.gateway.enums;


public enum PostPaymentResultStatus {
    NEW("New"),
    DUPLICATED("Duplicated");

    private final String name;

    PostPaymentResultStatus(String name) {
        this.name = name;
    }

    public String getName() {
        return this.name;
    }
}
