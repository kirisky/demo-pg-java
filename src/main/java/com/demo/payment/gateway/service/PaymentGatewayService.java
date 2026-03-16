package com.demo.payment.gateway.service;

import com.demo.payment.gateway.entity.Payment;
import com.demo.payment.gateway.model.PostPaymentRequest;
import com.demo.payment.gateway.model.PostPaymentResult;
import java.util.UUID;

public interface PaymentGatewayService {
    Payment getPaymentById(UUID id);
    PostPaymentResult processPayment(String requestId, PostPaymentRequest paymentRequest);
}
