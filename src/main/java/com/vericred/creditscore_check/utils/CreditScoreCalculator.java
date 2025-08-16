package com.vericred.creditscore_check.utils;

import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
@Slf4j
public class CreditScoreCalculator {

    private static final int MIN_CREDIT_SCORE = 300;
    private static final int MAX_CREDIT_SCORE = 850;
    private static final int BASE_SCORE = 650;
    private static final BigDecimal DEBT_TO_INCOME_THRESHOLD = new BigDecimal("0.36");

    public CreditScoreResponse calculate(CreditScoreRequest request) {
        int score = BASE_SCORE;
        List<String> positiveFactors = new ArrayList<>();
        List<String> negativeFactors = new ArrayList<>();

        // Payment History (35% weight)
        double paymentHistoryImpact = calculatePaymentHistoryImpact(request, positiveFactors, negativeFactors);
        score += (int) (paymentHistoryImpact * 0.35 * 200);

        // Debt-to-Income Ratio (30% weight)
        double dtiImpact = calculateDebtToIncomeImpact(request, positiveFactors, negativeFactors);
        score += (int) (dtiImpact * 0.30 * 200);

        // Credit History Length (15% weight)
        double historyLengthImpact = calculateCreditHistoryImpact(request, positiveFactors, negativeFactors);
        score += (int) (historyLengthImpact * 0.15 * 200);

        // Credit Inquiries (10% weight)
        double inquiriesImpact = calculateCreditInquiriesImpact(request, positiveFactors, negativeFactors);
        score += (int) (inquiriesImpact * 0.10 * 200);

        // Employment Stability (10% weight)
        double employmentImpact = calculateEmploymentImpact(request, positiveFactors, negativeFactors);
        score += (int) (employmentImpact * 0.10 * 200);

        // Ensure score is within bounds
        int finalScore = Math.max(MIN_CREDIT_SCORE, Math.min(MAX_CREDIT_SCORE, score));

        // Create factors map
        Map<String, Object> factors = new HashMap<>();
        if (!positiveFactors.isEmpty()) {
            factors.put("positive", positiveFactors);
        }
        if (!negativeFactors.isEmpty()) {
            factors.put("negative", negativeFactors);
        }

        // Generate recommendation
        String recommendation = generateRecommendation(finalScore);

        return CreditScoreResponse.builder()
                .userId(request.getUserId())
                .creditScore(finalScore)
                .scoreCategory(getCreditCategory(finalScore))
                .factors(factors)
                .timestamp(Instant.now())
                .recommendation(recommendation)
                .build();
    }

    private String generateRecommendation(int score) {
        if (score < 580) {
            return "Focus on paying bills on time and reducing outstanding debt";
        } else if (score < 670) {
            return "Continue making timely payments and consider paying down credit card balances";
        } else if (score < 740) {
            return "Good credit! Maintain your current good habits";
        } else if (score < 800) {
            return "Excellent credit! You qualify for the best rates";
        } else {
            return "Exceptional credit! You're in the top tier of borrowers";
        }
    }

    private String getCreditCategory(int score) {
        if (score >= 800) return "EXCEPTIONAL";
        if (score >= 740) return "VERY_GOOD";
        if (score >= 670) return "GOOD";
        if (score >= 580) return "FAIR";
        return "POOR";
    }

    private double calculatePaymentHistoryImpact(CreditScoreRequest request,
                                                 List<String> positiveFactors,
                                                 List<String> negativeFactors) {
        double impact = 0.8; // Base impact

        // Missed payments reduce score
        if (request.getMissedPayments() > 0) {
            double penalty = Math.min(0.5, request.getMissedPayments() * 0.1);
            impact -= penalty;
            negativeFactors.add("Has " + request.getMissedPayments() + " missed payment(s)");
        } else {
            positiveFactors.add("No missed payments");
        }

        return Math.max(0, impact);
    }

    private double calculateDebtToIncomeImpact(CreditScoreRequest request,
                                               List<String> positiveFactors,
                                               List<String> negativeFactors) {
        if (request.getMonthlyIncome().compareTo(BigDecimal.ZERO) == 0) {
            negativeFactors.add("No reported income");
            return 0.4;
        }

        BigDecimal dtiRatio = request.getTotalDebt().divide(
                request.getMonthlyIncome(), 2, RoundingMode.HALF_UP);

        if (dtiRatio.compareTo(DEBT_TO_INCOME_THRESHOLD) < 0) {
            positiveFactors.add("Healthy debt-to-income ratio (" + dtiRatio.setScale(2) + ")");
            return 1.0;
        } else if (dtiRatio.compareTo(new BigDecimal("0.5")) < 0) {
            negativeFactors.add("Moderate debt-to-income ratio (" + dtiRatio.setScale(2) + ")");
            return 0.7;
        } else {
            negativeFactors.add("High debt-to-income ratio (" + dtiRatio.setScale(2) + ")");
            return 0.4;
        }
    }

    private double calculateCreditHistoryImpact(CreditScoreRequest request,
                                                List<String> positiveFactors,
                                                List<String> negativeFactors) {
        int years = request.getCreditHistoryYears();

        if (years >= 10) {
            positiveFactors.add("Long credit history (" + years + " years)");
            return 1.0;
        } else if (years >= 7) {
            return 0.8;
        } else if (years >= 5) {
            return 0.7;
        } else if (years >= 3) {
            return 0.6;
        } else if (years >= 1) {
            negativeFactors.add("Short credit history (" + years + " years)");
            return 0.4;
        } else {
            negativeFactors.add("Very short credit history (" + years + " years)");
            return 0.2;
        }
    }

    private double calculateCreditInquiriesImpact(CreditScoreRequest request,
                                                  List<String> positiveFactors,
                                                  List<String> negativeFactors) {
        int inquiries = request.getCreditInquiries() != null ? request.getCreditInquiries() : 0;

        if (inquiries == 0) {
            positiveFactors.add("No recent credit inquiries");
            return 1.0;
        } else if (inquiries == 1) {
            return 0.8;
        } else if (inquiries <= 3) {
            negativeFactors.add(inquiries + " recent credit inquiries");
            return 0.6;
        } else {
            negativeFactors.add("Many recent credit inquiries (" + inquiries + ")");
            return 0.3;
        }
    }

    private double calculateEmploymentImpact(CreditScoreRequest request,
                                             List<String> positiveFactors,
                                             List<String> negativeFactors) {
        int years = request.getEmploymentYears();

        if (years >= 5) {
            positiveFactors.add("Stable employment (" + years + " years)");
            return 1.0;
        } else if (years >= 3) {
            return 0.8;
        } else if (years >= 1) {
            return 0.6;
        } else if (years == 0) {
            negativeFactors.add("No employment history");
            return 0.4;
        } else {
            negativeFactors.add("New employment (" + years + " years)");
            return 0.3;
        }
    }
}