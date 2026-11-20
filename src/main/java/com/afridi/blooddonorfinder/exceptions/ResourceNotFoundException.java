package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public class ResourceNotFoundException extends ApiException {
    public ResourceNotFoundException(ErrorCode errorCode, String message) {
        super(errorCode,message, HttpStatus.NOT_FOUND);
    }
}
