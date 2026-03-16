package com.demo.payment.gateway.entity;

import com.demo.payment.gateway.enums.PaymentStatus;
import com.demo.payment.gateway.utils.CardInfoHelper;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

public record Payment(
    UUID id,
    PaymentStatus status,
    String cardNumberLastFour,
    Integer expiryMonth,
    Integer expiryYear,
    String currency,
    Integer amount,
    LocalDateTime createdAt,
    String requestId,
    String fingerprint
) {
    public static Payment of(
        PaymentStatus status, String cardNumberLastFour, int expiryMonth, int expiryYear,
        String currency, int amount, String requestId, String fingerprint) {
        return new Payment(
            UUID.randomUUID(),
            status,
            CardInfoHelper.getLastFourCardNumber(cardNumberLastFour),
            expiryMonth,
            expiryYear,
            currency,
            amount,
            LocalDateTime.now(ZoneOffset.UTC),
            requestId,
            fingerprint
        );
    }
}
