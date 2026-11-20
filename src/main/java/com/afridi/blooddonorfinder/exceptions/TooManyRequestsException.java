package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class TooManyRequestsException extends ApiException {

    public TooManyRequestsException(
            ErrorCode errorCode,
            String message) {

        super(errorCode, message, HttpStatus.TOO_MANY_REQUESTS);
    }
}
