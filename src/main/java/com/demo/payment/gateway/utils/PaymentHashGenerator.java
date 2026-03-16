package com.demo.payment.gateway.utils;

import com.demo.payment.gateway.model.PostPaymentRequest;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;

public class PaymentHashGenerator {
    private static final String ALGORITHM_SHA_256 = "SHA-256";

    public static String generateHash(PostPaymentRequest paymentRequest) {

        try {
            var sha256MD = MessageDigest.getInstance(ALGORITHM_SHA_256);
            var requestString = buildPaymentString(paymentRequest);
            var paymentRequestHash = sha256MD.digest(requestString.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(paymentRequestHash);
        } catch (NoSuchAlgorithmException ex) {
            throw new RuntimeException(ALGORITHM_SHA_256 + "algorithm is not supported", ex);
        }

    }

    private static String buildPaymentString(PostPaymentRequest request) {
        return String.join(":",
            request.cardNumber(),
            CardInfoHelper.getExpiryDate(request.expiryMonth(), request.expiryYear()),
            request.currency(),
            request.amount().toString()
        );
    }
}
