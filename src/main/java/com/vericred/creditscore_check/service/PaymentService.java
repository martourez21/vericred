package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.exception.PaymentFailedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
@RequiredArgsConstructor
@Slf4j
public class PaymentService {

    public void chargeProration(String clientId, BigDecimal amount) {
        log.info("Charging proration amount {} for client: {}", amount, clientId);

        // Implementation would integrate with payment processor
        // For now, we'll simulate the payment
        if (amount.compareTo(BigDecimal.ZERO) > 0) {
            simulatePayment(clientId, amount);
        }
    }

    public void chargeSubscription(String clientId, BigDecimal amount) {
        log.info("Charging subscription amount {} for client: {}", amount, clientId);
        simulatePayment(clientId, amount);
    }

    private void simulatePayment(String clientId, BigDecimal amount) {
        // Simulate payment processing
        // In a real implementation, this would integrate with Stripe, PayPal, etc.

        // Simulate occasional payment failures for testing
        if (Math.random() < 0.05) { // 5% failure rate for simulation
            throw new PaymentFailedException(
                    "Payment failed for client: " + clientId,
                    "txn_" + System.currentTimeMillis(),
                    "INSUFFICIENT_FUNDS"
            );
        }

        log.info("Payment successful for client: {}, amount: {}", clientId, amount);
    }
}
