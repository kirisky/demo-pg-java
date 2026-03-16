package com.demo.payment.gateway.model;

import com.demo.payment.gateway.utils.CardInfoHelper;
import com.demo.payment.gateway.validation.CardExpiryDateValidation;
import com.demo.payment.gateway.validation.ValidCardExpiryDate;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;
import tools.jackson.databind.PropertyNamingStrategies.SnakeCaseStrategy;
import tools.jackson.databind.annotation.JsonNaming;
import java.io.Serializable;

@JsonNaming(SnakeCaseStrategy.class)
@ValidCardExpiryDate
public record PostPaymentRequest(
    @NotBlank @Size(min = 14, max = 19)
    @Pattern(regexp = "[0-9]+", message = "Card number must contain only digits")
    String cardNumber,

    @NotNull @Min(1) @Max(12)
    Integer expiryMonth,

    @NotNull @Positive
    Integer expiryYear,

    @NotBlank
    @Pattern(regexp = "EUR|USD|GBP", message = "Currency must be EUR, USD or GBP")
    String currency,

    @NotNull @Positive
    Integer amount,

    @NotBlank @Size(min = 3, max = 4)
    @Pattern(regexp = "[0-9]+", message = "CVV must contain only digits")
    String cvv
) implements Serializable, CardExpiryDateValidation {

    @Override
    public String toString() {
        return "PostPaymentRequest{" +
            "cardNumberLastFour=" + CardInfoHelper.getLastFourCardNumber(cardNumber) +
            ", expiryMonth=" + expiryMonth +
            ", expiryYear=" + expiryYear +
            ", currency='" + currency + '\'' +
            ", amount=" + amount +
            ", cvv=" + CardInfoHelper.maskCvv(cvv) +
            '}';
    }
}
