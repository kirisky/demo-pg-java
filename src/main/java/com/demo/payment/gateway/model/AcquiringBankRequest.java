package com.demo.payment.gateway.model;

import com.demo.payment.gateway.utils.CardInfoHelper;
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(SnakeCaseStrategy.class)
public record AcquiringBankRequest (
    String cardNumber,
    String expiryDate,
    String currency,
    int amount,
    String cvv
) {
    public static AcquiringBankRequest of(PostPaymentRequest postPaymentRequest) {
        return new AcquiringBankRequest(
            postPaymentRequest.cardNumber(),
            CardInfoHelper.getExpiryDate(postPaymentRequest.expiryMonth(), postPaymentRequest.expiryYear()),
            postPaymentRequest.currency(),
            postPaymentRequest.amount(),
            postPaymentRequest.cvv()
        );
    }

    @Override
    public String toString() {
        return "AcquiringBankRequest{" +
            "cardNumberLastFour=" + CardInfoHelper.getLastFourCardNumber(cardNumber) +
            ", expiryDate=" + expiryDate +
            ", currency='" + currency + '\'' +
            ", amount=" + amount +
            ", cvv=" + CardInfoHelper.maskCvv(cvv) +
            '}';
    }

}
