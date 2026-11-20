package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class AuthenticationFailedException extends ApiException {

    public AuthenticationFailedException(
            ErrorCode errorCode,
            String message) {

        super(errorCode, message, HttpStatus.UNAUTHORIZED);
    }
}