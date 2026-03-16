package com.demo.payment.gateway;

import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.enums.PaymentStatus;
import com.demo.payment.gateway.model.AcquiringBankRequest;
import com.demo.payment.gateway.model.AcquiringBankResponse;
import com.demo.payment.gateway.model.PostPaymentRequest;
import com.demo.payment.gateway.model.PostPaymentResponse;
import com.demo.payment.gateway.model.PostPaymentResult;
import com.demo.payment.gateway.utils.CardInfoHelper;
import java.time.Year;
import java.time.YearMonth;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

public class PaymentHelper {

    public static final String AUTHORIZED_CARD_NUMBER = "2222405343248877";
    public static final String UNAUTHORIZED_CARD_NUMBER = "2222405343248878";
    public static final String SERVICE_UNAVAILABLE_CARD_NUMBER = "2222405343248870";
    public static final String INVALID_CARD_NUMBER = "22224053432488772222405343248877";
    public static final String PAYMENT_CURRENCY = "EUR";
    public static final int PAYMENT_AMOUNT = 100;
    public static final String REQUEST_ID = "request-id-001";
    public static final String PAYMENT_FINGERPRINT = "payment-fingerprint-001";
    public static final int CARD_YEAR = Year.now().getValue() + 1;
    public static final int CARD_MONTH = 1;
    public static final String CARD_CVV = "123";
    public static final String AUTHORIZATION_CODE = "authorization code";

    public static PostPaymentRequest buildAuthorizedPaymentRequest() {
        return new PostPaymentRequest(
            AUTHORIZED_CARD_NUMBER,
            CARD_MONTH,
            CARD_YEAR,
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            CARD_CVV
        );
    }

    public static PostPaymentRequest buildInvalidCardNumberPaymentRequest() {
        return new PostPaymentRequest(
            INVALID_CARD_NUMBER,
            CARD_MONTH,
            CARD_YEAR,
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            CARD_CVV
        );
    }

    public static PostPaymentRequest buildExpiredCardPaymentRequest() {
        var currentYearMonth = YearMonth.now(ZoneOffset.UTC);
        return new PostPaymentRequest(
            AUTHORIZED_CARD_NUMBER,
            currentYearMonth.getMonthValue(),
            currentYearMonth.getYear(),
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            CARD_CVV
        );
    }

    public static PostPaymentRequest buildUnauthorizedPaymentRequest() {
        return new PostPaymentRequest(
            UNAUTHORIZED_CARD_NUMBER,
            CARD_MONTH,
            CARD_YEAR,
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            CARD_CVV
        );
    }

    public static PostPaymentRequest buildServiceUnavailablePaymentRequest() {
        return new PostPaymentRequest(
            SERVICE_UNAVAILABLE_CARD_NUMBER,
            CARD_MONTH,
            CARD_YEAR,
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            CARD_CVV
        );
    }

    public static Payment buildGetPaymentPostWithStatusAndCardNumber(
        PaymentStatus paymentStatus, String cardNumber) {
        return Payment.of(
            paymentStatus,
            CardInfoHelper.getLastFourCardNumber(cardNumber),
            CARD_MONTH,
            CARD_YEAR,
            PAYMENT_CURRENCY,
            PAYMENT_AMOUNT,
            REQUEST_ID,
            PAYMENT_FINGERPRINT
        );
    }

    public static void verifyPostPaymentResponse(
        PostPaymentResponse postPaymentResponse,
        PostPaymentRequest paymentRequest,
        PaymentStatus paymentStatus) {

        assertThat(postPaymentResponse).isNotNull();
        assertThat(postPaymentResponse.id()).isNotNull();
        assertThat(postPaymentResponse.cardNumberLastFour())
            .isEqualTo(CardInfoHelper.getLastFourCardNumber(paymentRequest.cardNumber()));
        assertThat(postPaymentResponse.status()).isEqualTo(paymentStatus);
        assertThat(postPaymentResponse.amount()).isEqualTo(paymentRequest.amount());
        assertThat(postPaymentResponse.currency()).isEqualTo(paymentRequest.currency());
        assertThat(postPaymentResponse.expiryMonth()).isEqualTo(paymentRequest.expiryMonth());
        assertThat(postPaymentResponse.expiryYear()).isEqualTo(paymentRequest.expiryYear());
    }

    public static void verifyPostPaymentResult(
        PostPaymentResult postPaymentResult,
        PostPaymentRequest paymentRequest,
        PaymentStatus paymentStatus) {

        var postPayment = postPaymentResult.payment();
        assertThat(postPayment).isNotNull();
        assertThat(postPayment.id()).isNotNull();
        assertThat(postPayment.cardNumberLastFour())
            .isEqualTo(CardInfoHelper.getLastFourCardNumber(paymentRequest.cardNumber()));
        assertThat(postPayment.status()).isEqualTo(paymentStatus);
        assertThat(postPayment.amount()).isEqualTo(paymentRequest.amount());
        assertThat(postPayment.currency()).isEqualTo(paymentRequest.currency());
        assertThat(postPayment.expiryMonth()).isEqualTo(paymentRequest.expiryMonth());
        assertThat(postPayment.expiryYear()).isEqualTo(paymentRequest.expiryYear());
    }

    public static AcquiringBankRequest buildAcquiringBankRequest(PostPaymentRequest paymentRequest) {
        var expireDate = CardInfoHelper
            .getExpiryDate(paymentRequest.expiryMonth(), paymentRequest.expiryYear());
        return new AcquiringBankRequest(
            paymentRequest.cardNumber(),
            expireDate,
            paymentRequest.currency(),
            paymentRequest.amount(),
            paymentRequest.cvv()
        );
    }

    public static AcquiringBankResponse buildAcquiringBankResponse(boolean authorized) {
        return new AcquiringBankResponse(
            authorized,
            AUTHORIZATION_CODE
        );
    }
}
