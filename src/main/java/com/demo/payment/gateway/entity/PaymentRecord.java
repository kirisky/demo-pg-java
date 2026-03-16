package com.demo.payment.gateway.entity;

import com.demo.payment.gateway.enums.PaymentRequestStatus;

public record PaymentRecord(
    String requestId,
    String fingerprint,
    PaymentRequestStatus status,
    Payment payment
) {
    public static PaymentRecord of(
        String requestId, String fingerprint, PaymentRequestStatus status, Payment payment) {
        return new PaymentRecord(
            requestId,
            fingerprint,
            status,
            payment
        );
    }

    public static PaymentRecord markProcessing(String requestId, String fingerprint) {
        return of(requestId, fingerprint, PaymentRequestStatus.PROCESSING, null);
    }

    public static PaymentRecord markCompleted(
        String requestId, String fingerprint, Payment payment) {
        return of(requestId, fingerprint, PaymentRequestStatus.COMPLETED, payment);
    }

    public static PaymentRecord markFailed(String requestId, String fingerprint) {
        return of(requestId, fingerprint, PaymentRequestStatus.FAILED, null);
    }
}
