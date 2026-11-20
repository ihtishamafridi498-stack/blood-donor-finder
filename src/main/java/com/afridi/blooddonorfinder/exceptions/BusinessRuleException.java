package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class BusinessRuleException extends ApiException {

    public BusinessRuleException(
            ErrorCode errorCode,
            String message) {

        super(errorCode, message, HttpStatus.BAD_REQUEST);
    }
}