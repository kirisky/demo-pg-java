package com.demo.payment.gateway.service;

import com.demo.payment.gateway.client.AcquiringBankClient;
import com.demo.payment.gateway.enums.PaymentStatus;
import com.demo.payment.gateway.exception.EventProcessingException;
import com.demo.payment.gateway.repository.PaymentsRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import java.util.Optional;

import static com.demo.payment.gateway.PaymentHelper.*;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PaymentGatewayServiceImplUnitTest {

    @Mock
    private PaymentsRepository paymentsRepository;
    @Mock
    private AcquiringBankClient acquiringBankClient;

    @InjectMocks
    private PaymentGatewayServiceImpl paymentGatewayService;

    @Test
    void processPayment_shouldReturnResponseWithAuthorizedStatus_whenAcquiringBankIsAuthorized() {
        var postPaymentRequest = buildAuthorizedPaymentRequest();
        var acquiringBankRequest = buildAcquiringBankRequest(postPaymentRequest);
        var acquiringBankResponse = buildAcquiringBankResponse(true);

        when(acquiringBankClient.sendPayment(acquiringBankRequest))
            .thenReturn(acquiringBankResponse);

        var postPaymentResult = paymentGatewayService
            .processPayment(REQUEST_ID, postPaymentRequest);

        verifyPostPaymentResult(
            postPaymentResult, postPaymentRequest, PaymentStatus.AUTHORIZED);
    }

    @Test
    void processPayment_shouldReturnResponseWithDeclinedStatus_whenAcquiringBankIsDeclined() {
        var postPaymentRequest = buildAuthorizedPaymentRequest();
        var acquiringBankRequest = buildAcquiringBankRequest(postPaymentRequest);
        var acquiringBankResponse = buildAcquiringBankResponse(false);

        when(acquiringBankClient.sendPayment(acquiringBankRequest))
            .thenReturn(acquiringBankResponse);

        var postPaymentResult = paymentGatewayService
            .processPayment(REQUEST_ID, postPaymentRequest);

        verifyPostPaymentResult(
            postPaymentResult, postPaymentRequest, PaymentStatus.DECLINED);
    }

    @Test
    void getPaymentById_shouldReturnGetPaymentResponse_whenIdExists() {
        var payment = buildGetPaymentPostWithStatusAndCardNumber(
                PaymentStatus.AUTHORIZED, AUTHORIZED_CARD_NUMBER);

        when(paymentsRepository.getPayment(payment.id())).thenReturn(Optional.of(payment));

        var actualGetPayment = paymentGatewayService.getPaymentById(payment.id());

        assertThat(actualGetPayment).isNotNull();
        assertThat(actualGetPayment.id()).isEqualTo(payment.id());
        assertThat(actualGetPayment.status()).isEqualTo(payment.status());
    }

    @Test
    void getPaymentById_shouldThrowEventProcessingException_whenPaymentDoesNotExist() {
        var postPaymentResponse = buildGetPaymentPostWithStatusAndCardNumber(PaymentStatus.AUTHORIZED,
            AUTHORIZED_CARD_NUMBER);
        when(paymentsRepository.getPayment(postPaymentResponse.id())).thenReturn(Optional.empty());

        assertThrows(EventProcessingException.class,
            () -> paymentGatewayService.getPaymentById(postPaymentResponse.id()));
    }

}
