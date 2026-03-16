package com.demo.payment.gateway.utils;

import java.util.Objects;

public class CardInfoHelper {

    private static final int KEEL_CARD_NUMBER_LENGTH = 4;

    public static String getExpiryDate(int expiryMonth, int expiryYear) {
        return String.format("%02d/%04d", expiryMonth, expiryYear);
    }

    public static String maskCardNumber(String cardNumber) {
        if (Objects.isNull(cardNumber)) {
            return null;
        }
        var maskLength = cardNumber.length() - KEEL_CARD_NUMBER_LENGTH;
        return "*".repeat(maskLength) + getLastFourCardNumber(cardNumber);
    }

    public static String maskCvv(String cvv) {
        if (Objects.isNull(cvv)) {
            return null;
        }
        return "*".repeat(cvv.length());
    }

    public static String getLastFourCardNumber(String cardNumber) {
        if (Objects.isNull(cardNumber)) {
            return null;
        }
        return cardNumber.substring(cardNumber.length() - KEEL_CARD_NUMBER_LENGTH);
    }
}
