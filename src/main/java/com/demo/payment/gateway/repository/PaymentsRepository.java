package com.demo.payment.gateway.repository;

import com.demo.payment.gateway.entity.Payment;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import com.demo.payment.gateway.entity.PaymentRecord;
import com.demo.payment.gateway.enums.PaymentRequestStatus;
import org.springframework.stereotype.Repository;

@Repository
public class PaymentsRepository {

    private final ConcurrentHashMap<UUID, Payment> payments = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, PaymentRecord> paymentRecords =
        new ConcurrentHashMap<>();

    public Optional<Payment> getPayment(UUID id) {
        return Optional.ofNullable(payments.get(id));
    }

    public PaymentRecord putIfAbsent(PaymentRecord paymentRecord) {
        return paymentRecords.putIfAbsent(paymentRecord.requestId(),
            paymentRecord);
    }

    public void markCompleted(String requestId, Payment payment) {
        paymentRecords.computeIfPresent(requestId, (_, paymentRecord) -> {
            if (Objects.isNull(paymentRecord.status())) {
                throw new IllegalStateException("Payment request is not in processing state");
            }
            if (paymentRecord.status() == PaymentRequestStatus.COMPLETED
                || paymentRecord.status() == PaymentRequestStatus.FAILED) {
                return paymentRecord;
            }
            payments.put(payment.id(), payment);
            return PaymentRecord.markCompleted(requestId, paymentRecord.fingerprint(), payment);
        });
    }

    public void markFailed(String requestId) {
        paymentRecords.computeIfPresent(requestId, (_, paymentRecord) ->
            PaymentRecord.markFailed(requestId, paymentRecord.fingerprint()));
    }

}
