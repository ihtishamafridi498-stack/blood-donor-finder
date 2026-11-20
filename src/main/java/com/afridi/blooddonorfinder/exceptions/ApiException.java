package com.afridi.blooddonorfinder.exceptions;

import com.afridi.blooddonorfinder.enums.ErrorCode;
import org.springframework.http.HttpStatus;

public abstract class ApiException extends RuntimeException {

    private final ErrorCode errorCode;
    private final HttpStatus status;

    protected ApiException(
            ErrorCode errorCode,
            String message,
            HttpStatus status) {

        super(message);
        this.errorCode = errorCode;
        this.status = status;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }

    public HttpStatus getStatus() {
        return status;
    }

}
