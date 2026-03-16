package com.demo.payment.gateway.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import java.time.YearMonth;
import java.time.ZoneOffset;
import java.util.Objects;

public class CardExpiryDateValidator implements
    ConstraintValidator<ValidCardExpiryDate, CardExpiryDateValidation> {

    @Override
    public boolean isValid(CardExpiryDateValidation value, ConstraintValidatorContext context) {
        if (Objects.isNull(value)
            || Objects.isNull(value.expiryMonth())
            || Objects.isNull(value.expiryYear())) {
            return true;
        }
        var isValidExpiryDate = YearMonth
            .of(value.expiryYear(), value.expiryMonth())
            .isAfter(YearMonth.now(ZoneOffset.UTC));
        if (isValidExpiryDate) {
            return true;
        }
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate("the card is expired")
            .addPropertyNode("expiry_month | expiry_year")
            .addConstraintViolation();
        return false;
    }
}
