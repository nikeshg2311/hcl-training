package com.hcl.training.booksapi.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class IsbnValidator implements ConstraintValidator<ValidIsbn, String> {
    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        if (value == null) return true;
        if (value.length() > 25 || !value.matches("[0-9]+(?:[ -][0-9]+)*[ -]?[0-9Xx]")) return false;
        String digits = value.replace("-", "").replace(" ", "");
        int sum = 0;
        if (digits.length() == 10) {
            for (int i = 0; i < 10; i++) {
                // X is allowed only as the last digit, where it represents ten.
                sum += Character.digit(digits.charAt(i), 11) * (10 - i);
            }
            return sum % 11 == 0;
        }
        if (!digits.matches("97[89][0-9]{10}")) return false;
        for (int i = 0; i < 13; i++) {
            sum += (digits.charAt(i) - '0') * (i % 2 == 0 ? 1 : 3);
        }
        return sum % 10 == 0;
    }
}
