package com.vericred.creditscore_check.exception;

public class SubscriptionNotFoundException extends CreditScoringApiException {
    public SubscriptionNotFoundException(String clientId) {
        super("Subscription not found for client: " + clientId);
    }
}
