package com.demo.payment.gateway.model;

import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import tools.jackson.databind.annotation.JsonNaming;

@JsonNaming(SnakeCaseStrategy.class)
public record AcquiringBankResponse(
    boolean authorized,
    String authorizationCode
) {}
