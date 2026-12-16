package com.hcl.jfs27.ticket.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class PriorityValidator implements ConstraintValidator<ValidPriority, String> {
    private static final java.util.Set<String> ALLOWED =
            java.util.Set.of("LOW", "MEDIUM", "HIGH", "CRITICAL");

    @Override
    public boolean isValid(String value, ConstraintValidatorContext context) {
        return value == null || isAllowed(value);
    }

    public static boolean isAllowed(String value) {
        return ALLOWED.contains(value.trim().toUpperCase(java.util.Locale.ROOT));
    }
}
