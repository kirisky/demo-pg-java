package com.demo.payment.gateway.controller;

import com.demo.payment.gateway.enums.PostPaymentResultStatus;
import com.demo.payment.gateway.model.GetPaymentResponse;
import com.demo.payment.gateway.model.PostPaymentRequest;
import com.demo.payment.gateway.model.PostPaymentResponse;
import com.demo.payment.gateway.service.PaymentGatewayService;
import java.util.UUID;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.demo.payment.gateway.utils.Constants.HEADER_IDEMPOTENCY_KEY;

@RestController
@RequestMapping("payment")
@RequiredArgsConstructor
@Validated
public class PaymentGatewayController {

    private final PaymentGatewayService paymentGatewayService;

    @GetMapping("/{id}")
    public ResponseEntity<GetPaymentResponse> getPostPaymentEventById(@PathVariable UUID id) {
        return ResponseEntity.ok().body(
            GetPaymentResponse.of(paymentGatewayService.getPaymentById(id)));
    }

    @PostMapping
    public ResponseEntity<PostPaymentResponse> postPaymentEvent(
            @RequestHeader(HEADER_IDEMPOTENCY_KEY) @NotBlank String requestId,
            @RequestBody @Valid PostPaymentRequest paymentRequest) {

        var postPaymentResult = paymentGatewayService.processPayment(requestId, paymentRequest);
        var postPaymentResponse = PostPaymentResponse.of(postPaymentResult.payment());
        return postPaymentResult.status().equals(PostPaymentResultStatus.DUPLICATED)
            ? ResponseEntity.status(HttpStatus.ACCEPTED).body(postPaymentResponse)
            : ResponseEntity.status(HttpStatus.CREATED).body(postPaymentResponse);
    }
}
