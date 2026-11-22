package com.afridi.blooddonorfinder.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;

public class AtLeastOneContactValidator
        implements ConstraintValidator<AtLeastOneContact, ContactInfo> {

    @Override
    public boolean isValid(ContactInfo value, ConstraintValidatorContext context) {
        if (value == null) {
            return true;
        }
        return hasText(value.email()) || hasText(value.phone());
    }

    private boolean hasText(String s) {
        return s != null && !s.isBlank();
    }
}