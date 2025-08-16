package com.vericred.creditscore_check.exception;

public class CircuitBreakerOpenException extends CreditScoringApiException {
    public CircuitBreakerOpenException(String service) {
        super("Circuit breaker is open for service: " + service);
    }
}
