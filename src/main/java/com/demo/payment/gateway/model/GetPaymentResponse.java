package com.demo.payment.gateway.model;

import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.enums.PaymentStatus;
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import tools.jackson.databind.annotation.JsonNaming;
import java.util.UUID;

@JsonNaming(SnakeCaseStrategy.class)
public record GetPaymentResponse(
    UUID id,
    PaymentStatus status,
    String cardNumberLastFour,
    Integer expiryMonth,
    Integer expiryYear,
    String currency,
    Integer amount
) {
    public static GetPaymentResponse of(Payment payment) {
        return new GetPaymentResponse(
            payment.id(),
            payment.status(),
            payment.cardNumberLastFour(),
            payment.expiryMonth(),
            payment.expiryYear(),
            payment.currency(),
            payment.amount()
        );
    }
}
