package com.vericred.creditscore_check.exception;

import lombok.Getter;

@Getter
public class InvalidTokenException extends CreditScoringApiException {
    private final String token;
    private final String tokenType;

    public InvalidTokenException(String message, String token, String tokenType) {
        super(message);
        this.token = token;
        this.tokenType = tokenType;
    }

    public InvalidTokenException(String message) {
        super(message);
        this.token = null;
        this.tokenType = "UNKNOWN";
    }
}
