//package com.vericred.creditscore_check.service;
//
//import io.micrometer.core.instrument.*;
//import org.springframework.stereotype.Component;
//
//@Component
//public class CreditScoringMetrics {
//
//    private final MeterRegistry meterRegistry;
//
//    // Base counters without tags (for total)
//    private final Counter creditScoreCalculations;
//    private final Timer creditScoreProcessingTime;
//    private final Gauge activeSubscriptions;
//
//    public CreditScoringMetrics(MeterRegistry meterRegistry) {
//        this.meterRegistry = meterRegistry;
//
//        this.creditScoreCalculations = Counter.builder("credit_score_calculations_total")
//                .description("Total number of credit score calculations")
//                .register(meterRegistry);
//
//        this.creditScoreProcessingTime = Timer.builder("credit_score_processing_time")
//                .description("Time taken to process credit score calculations")
//                .register(meterRegistry);
//
//        this.activeSubscriptions = Gauge.builder("active_subscriptions", this, CreditScoringMetrics::getActiveSubscriptionCount)
//                .description("Number of active subscriptions")
//                .register(meterRegistry);
//    }
//
//    /**
//     * Record a credit score calculation with a "tier" tag.
//     * Each unique "tier" creates a separate Counter instance.
//     */
//    public void recordCreditScoreCalculation(String tier) {
//        Counter.builder("credit_score_calculations_total")
//                .description("Total number of credit score calculations")
//                .tag("tier", tier)
//                .register(meterRegistry)
//                .increment();
//    }
//
//    /**
//     * Starts a processing timer sample for measuring durations.
//     */
//    public Timer.Sample startProcessingTimer() {
//        return Timer.start(meterRegistry);
//    }
//
//    private double getActiveSubscriptionCount() {
//        // TODO: Implement actual logic to get active subscription count
//        return 0.0;
//    }
//}
