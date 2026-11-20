package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class ForbiddenOperationException extends ApiException {

    public ForbiddenOperationException(
            ErrorCode errorCode,
            String message) {

        super(errorCode, message, HttpStatus.FORBIDDEN);
    }
}
