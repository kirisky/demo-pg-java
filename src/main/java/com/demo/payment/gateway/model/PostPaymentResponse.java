package com.demo.payment.gateway.model;

import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.enums.PaymentStatus;
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import tools.jackson.databind.annotation.JsonNaming;
import java.util.UUID;

@JsonNaming(SnakeCaseStrategy.class)
public record PostPaymentResponse(
    UUID id,
    PaymentStatus status,
    String cardNumberLastFour,
    Integer expiryMonth,
    Integer expiryYear,
    String currency,
    Integer amount
) {
    public static PostPaymentResponse of(Payment payment) {
        return new PostPaymentResponse(
            payment.id(),
            payment.status(),
            payment.cardNumberLastFour(),
            payment.expiryMonth(),
            payment.expiryYear(),
            payment.currency(),
            payment.amount()
        );
    }

    @Override
    public String toString() {
        return "PostPaymentResponse{" +
            "id=" + id +
            ", status=" + status +
            ", cardNumberLastFour=" + cardNumberLastFour +
            ", expiryMonth=" + expiryMonth +
            ", expiryYear=" + expiryYear +
            ", currency='" + currency + '\'' +
            ", amount=" + amount +
            '}';
    }
}
