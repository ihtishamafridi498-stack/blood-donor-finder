package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class ConflictException extends ApiException {

    public ConflictException(
            ErrorCode errorCode,
            String message) {

        super(errorCode, message, HttpStatus.CONFLICT);
    }
}