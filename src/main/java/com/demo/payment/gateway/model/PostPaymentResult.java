package com.demo.payment.gateway.model;

import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.enums.PostPaymentResultStatus;

public record PostPaymentResult(
    PostPaymentResultStatus status,
    Payment payment
) {
    public static PostPaymentResult of(PostPaymentResultStatus status, Payment payment) {
        return new PostPaymentResult(status, payment);
    }
}
