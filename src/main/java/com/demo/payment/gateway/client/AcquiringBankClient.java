package com.demo.payment.gateway.client;

import com.demo.payment.gateway.exception.AcquiringBank4xxErrorException;
import com.demo.payment.gateway.exception.AcquiringBank5xxErrorException;
import com.demo.payment.gateway.model.AcquiringBankRequest;
import com.demo.payment.gateway.model.AcquiringBankResponse;
import com.demo.payment.gateway.utils.CardInfoHelper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;


@Component
@RequiredArgsConstructor
@Slf4j
public class AcquiringBankClient {

    private static final String ACQUIRING_BANK_PAYMENTS_ENDPOINT = "/payments";

    private final RestClient acquiringBankRestClient;

    public AcquiringBankResponse sendPayment(AcquiringBankRequest paymentRequest) {
        var maskedCardNumber = CardInfoHelper.maskCardNumber(paymentRequest.cardNumber());
        log.debug("Card number {} is sending payment request to the acquiring bank",
            maskedCardNumber);
        var response = acquiringBankRestClient.post()
            .uri(ACQUIRING_BANK_PAYMENTS_ENDPOINT)
            .contentType(MediaType.APPLICATION_JSON)
            .body(paymentRequest)
            .retrieve()
            .onStatus(HttpStatusCode::is4xxClientError, (_, httpResponse) ->
                handle4xxClientError(httpResponse.getStatusCode(), maskedCardNumber))
            .onStatus(HttpStatusCode::is5xxServerError, (_, httpResponse) ->
                handle5xxServerError(httpResponse.getStatusCode(), maskedCardNumber))
            .toEntity(AcquiringBankResponse.class);
        if (response.hasBody()) {
            return response.getBody();
        }
        log.error("Acquiring bank service returned an empty response for card [{}]", maskedCardNumber);
        throw new AcquiringBank5xxErrorException("Acquiring bank returned an empty response");
    }

    private void handle4xxClientError(HttpStatusCode httpStatusCode, String maskedCardNumber) {
        log.warn("Acquiring bank service returned a 4xx error for card [{}], StatusCode: [{}]",
            maskedCardNumber, httpStatusCode);
        throw new AcquiringBank4xxErrorException(
            "Acquiring bank returned 4xx status code: [" + httpStatusCode + "]");
    }

    private void handle5xxServerError(HttpStatusCode httpStatusCode, String maskedCardNumber) {
        log.warn("Acquiring bank service returned a 5xx error for card [{}], StatusCode: [{}]",
            maskedCardNumber, httpStatusCode);
        throw new AcquiringBank5xxErrorException(
            "Acquiring bank returned 5xx status code: [" + httpStatusCode + "]");
    }

}
