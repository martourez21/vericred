package com.vericred.creditscore_check.exception;

public class CustomerNotFoundException extends CreditScoringApiException {
    public CustomerNotFoundException(String customerId) {
        super("Customer not found: " + customerId);
    }
}
