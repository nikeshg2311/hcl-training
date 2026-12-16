package com.hcl.jfs27.ticket.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Target({ElementType.FIELD, ElementType.PARAMETER, ElementType.RECORD_COMPONENT})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = PriorityValidator.class)
public @interface ValidPriority {
    String message() default "must be LOW, MEDIUM, HIGH or CRITICAL";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
