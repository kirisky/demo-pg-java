package com.demo.payment.gateway.configuration;

import jakarta.validation.constraints.Positive;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@ConfigurationProperties(prefix = "payment-gateway.rest-client-configuration")
@Validated
public record RestClientProps(
    @Positive int timeout,
    @Positive int maxConnectionsPerRoute,
    @Positive int maxPoolSize
) {}