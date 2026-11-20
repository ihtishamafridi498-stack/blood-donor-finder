package com.afridi.blooddonorfinder.dtos.response;

public record FieldErrorResponse(
        String field,
        String message
) {
}
