package com.vericred.creditscore_check.dto;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CreditScoreRequest {

    @NotBlank(message = "User ID is required")
    private String userId;

    @NotNull(message = "Monthly income is required")
    @PositiveOrZero(message = "Monthly income must be positive or zero")
    private BigDecimal monthlyIncome;

    @NotNull(message = "Total debt is required")
    @PositiveOrZero(message = "Total debt must be positive or zero")
    private BigDecimal totalDebt;

    @NotNull(message = "Employment years is required")
    @Min(value = 0, message = "Employment years cannot be negative")
    private Integer employmentYears;

    @NotNull(message = "Credit history years is required")
    @Min(value = 0, message = "Credit history years cannot be negative")
    private Integer creditHistoryYears;

    @PositiveOrZero(message = "Credit inquiries must be positive or zero")
    private Integer creditInquiries;

    @PositiveOrZero(message = "Missed payments must be positive or zero")
    private Integer missedPayments;
}