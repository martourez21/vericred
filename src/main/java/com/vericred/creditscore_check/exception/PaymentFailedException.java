package com.vericred.creditscore_check.exception;

import lombok.Getter;

@Getter
public class PaymentFailedException extends CreditScoringApiException {
    private final String paymentId;
    private final String reason;

    public PaymentFailedException(String message, String paymentId, String reason) {
        super(message);
        this.paymentId = paymentId;
        this.reason = reason;
    }
}
