package com.afridi.blooddonorfinder.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = AtLeastOneContactValidator.class)
@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
public @interface AtLeastOneContact {
    String message() default "Either email or phone is required";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}