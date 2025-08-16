package com.vericred.creditscore_check.exception;

import lombok.Getter;

public class RateLimitExceededException extends RuntimeException {

    public RateLimitExceededException(String message) {
        super(message);
    }
}
