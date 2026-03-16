package com.demo.payment.gateway.configuration;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import org.hibernate.validator.constraints.URL;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "payment-gateway.acquiring-bank-configuration")
@Validated
public record AcquiringBankProps(
    @NotBlank @URL String host,
    @Positive int socketTimeout,
    @Positive int connectionTimeout
) {}