package com.afridi.blooddonorfinder.dtos.response;

import java.time.Instant;
import java.util.List;


public record ErrorResponse(
        int status,
        String errorCode,
        String message,
        String path,
        Instant timestamp,
        List<FieldErrorResponse> fieldErrors
) {
}
