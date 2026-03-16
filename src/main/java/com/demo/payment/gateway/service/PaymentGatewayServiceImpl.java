package com.demo.payment.gateway.service;

import com.demo.payment.gateway.client.AcquiringBankClient;
import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.entity.PaymentRecord;
import com.demo.payment.gateway.enums.PaymentRequestStatus;
import com.demo.payment.gateway.enums.PaymentStatus;
import com.demo.payment.gateway.enums.PostPaymentResultStatus;
import com.demo.payment.gateway.exception.AcquiringBank4xxErrorException;
import com.demo.payment.gateway.exception.AcquiringBank5xxErrorException;
import com.demo.payment.gateway.exception.EventProcessingException;
import com.demo.payment.gateway.exception.IdempotentRequestConflictException;
import com.demo.payment.gateway.exception.IdempotentRequestUnprocessableContentException;
import com.demo.payment.gateway.model.AcquiringBankRequest;
import com.demo.payment.gateway.model.AcquiringBankResponse;
import com.demo.payment.gateway.model.PostPaymentRequest;
import com.demo.payment.gateway.model.PostPaymentResult;
import com.demo.payment.gateway.repository.PaymentsRepository;
import java.util.Objects;
import java.util.UUID;
import com.demo.payment.gateway.utils.CardInfoHelper;
import com.demo.payment.gateway.utils.PaymentHashGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClientException;

@Service
@Slf4j
@RequiredArgsConstructor
public class PaymentGatewayServiceImpl implements PaymentGatewayService {

    private final PaymentsRepository paymentsRepository;
    private final AcquiringBankClient acquiringBankClient;

    public Payment getPaymentById(UUID id) {
        return paymentsRepository.getPayment(id)
            .orElseThrow(() ->
                new EventProcessingException("Cannot find payment event with ID " + id));
    }

    public PostPaymentResult processPayment(String requestId, PostPaymentRequest postPaymentRequest) {
        log.info("Processing payment request with ID: {}", requestId);
        var paymentFingerprint = PaymentHashGenerator.generateHash(postPaymentRequest);
        var existingPaymentRecord = paymentsRepository
            .putIfAbsent(PaymentRecord.markProcessing(requestId, paymentFingerprint));
        if (Objects.nonNull(existingPaymentRecord)) {
            return verifyIdempotentRecord(existingPaymentRecord, paymentFingerprint);
        }
        try {
            var paymentStatus = getPaymentStatus(
                acquiringBankClient.sendPayment(AcquiringBankRequest.of(postPaymentRequest)));
            var payment =
                buildPayment(postPaymentRequest, paymentStatus, requestId, paymentFingerprint);
            paymentsRepository.markCompleted(requestId, payment);
            return PostPaymentResult.of(PostPaymentResultStatus.NEW, payment);
        } catch (AcquiringBank4xxErrorException ex) {
            log.error("4xx Error when processing payment request with ID: {}", requestId);
            paymentsRepository.markFailed(requestId);
            throw ex;
        } catch (AcquiringBank5xxErrorException | RestClientException ex) {
            log.error("5xx Error processing payment request with ID: {}", requestId);
            paymentsRepository.markFailed(requestId);
            throw ex;
        } catch (RuntimeException ex) {
            log.error("Error processing payment request with ID: {}", requestId);
            paymentsRepository.markFailed(requestId);
            throw ex;
        }
    }

    private PaymentStatus getPaymentStatus(AcquiringBankResponse acquiringBankResponse) {
        return acquiringBankResponse.authorized()
            ? PaymentStatus.AUTHORIZED
            : PaymentStatus.DECLINED;
    }

    private PostPaymentResult verifyIdempotentRecord(
        PaymentRecord paymentRequestIdempotency, String paymentFingerprint) {

        if (!paymentFingerprint.equals(paymentRequestIdempotency.fingerprint())) {
            log.info("The idempotency key is used for a different payload. requestId=[{}]",
                paymentRequestIdempotency.requestId()
            );
            throw new IdempotentRequestUnprocessableContentException("Idempotent request detected.");
        }

        if (paymentRequestIdempotency.status() == PaymentRequestStatus.PROCESSING) {
            log.info("The request with the idempotency key is being processed. requestId=[{}]",
                paymentRequestIdempotency.requestId()
            );
            throw new IdempotentRequestConflictException("Idempotent request detected.");
        }

        if (paymentRequestIdempotency.status() == PaymentRequestStatus.FAILED) {
            log.info("The request with the idempotency key is failed, please create a new one. requestId=[{}]",
                paymentRequestIdempotency.requestId()
            );
            throw new IdempotentRequestConflictException("Idempotent request detected.");
        }

        return PostPaymentResult.of(
            PostPaymentResultStatus.DUPLICATED, paymentRequestIdempotency.payment());
    }

    private Payment buildPayment(
        PostPaymentRequest paymentRequest, PaymentStatus paymentStatus,
        String requestId, String paymentFingerprint) {
        return Payment.of(
            paymentStatus,
            CardInfoHelper.getLastFourCardNumber(paymentRequest.cardNumber()),
            paymentRequest.expiryMonth(),
            paymentRequest.expiryYear(),
            paymentRequest.currency(),
            paymentRequest.amount(),
            requestId,
            paymentFingerprint
        );
    }

}
