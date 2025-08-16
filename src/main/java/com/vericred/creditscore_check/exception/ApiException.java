package com.vericred.creditscore_check.exception;

import lombok.Getter;

@Getter
public class ApiException extends Exception {
    private final int statusCode;
    private final String errorCode;

    public ApiException(String message) {
        super(message);
        this.statusCode = 500;
        this.errorCode = "UNKNOWN_ERROR";
    }

    public ApiException(String message, Throwable cause) {
        super(message, cause);
        this.statusCode = 500;
        this.errorCode = "UNKNOWN_ERROR";
    }

    public ApiException(String message, int statusCode, String errorCode) {
        super(message);
        this.statusCode = statusCode;
        this.errorCode = errorCode;
    }
}
