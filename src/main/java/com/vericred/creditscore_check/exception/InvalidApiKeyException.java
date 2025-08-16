package com.vericred.creditscore_check.exception;

import lombok.Getter;

@Getter
public class InvalidApiKeyException extends RuntimeException {

    public InvalidApiKeyException(String message) {
        super(message);
    }
}
