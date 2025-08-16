package com.vericred.creditscore_check.service;

import com.vericred.creditscore_check.dto.DeveloperDashboard;
import com.vericred.creditscore_check.dto.TestDataSet;
import com.vericred.creditscore_check.dto.UsageStatsResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.ArrayList;

@Service
@RequiredArgsConstructor
@Slf4j
public class DeveloperPortalService {

    private final UsageMetricService usageMetricService;
    private final SubscriptionService subscriptionService;

    public DeveloperDashboard createDashboard(String clientId) {
        UsageStatsResponse usageStats = usageMetricService.getUsageStats(clientId);
        var subscription = subscriptionService.getActiveSubscription(clientId);

        return DeveloperDashboard.builder()
                .clientId(clientId)
                .subscriptionTier(subscription.getTier().toString())
                .usageStats(usageStats)
                .apiKeysCount(5) // Placeholder
                .lastApiCall("2024-01-15T10:30:00Z") // Placeholder
                .build();
    }

    public List<TestDataSet> getSandboxTestData() {
        List<TestDataSet> testData = new ArrayList<>();

        testData.add(TestDataSet.builder()
                .name("High Credit Score User")
                .description("User with excellent credit history")
                .userData("""
                {
                    "user_id": "test-user-excellent",
                    "monthly_income": 75000,
                    "total_debt": 5000,
                    "employment_years": 8,
                    "credit_history_years": 15
                }
                """)
                .expectedScore(785)
                .build());

        testData.add(TestDataSet.builder()
                .name("Average Credit Score User")
                .description("User with fair credit history")
                .userData("""
                {
                    "user_id": "test-user-fair",
                    "monthly_income": 45000,
                    "total_debt": 15000,
                    "employment_years": 3,
                    "credit_history_years": 5
                }
                """)
                .expectedScore(650)
                .build());

        testData.add(TestDataSet.builder()
                .name("Low Credit Score User")
                .description("User with poor credit history")
                .userData("""
                {
                    "user_id": "test-user-poor",
                    "monthly_income": 25000,
                    "total_debt": 35000,
                    "employment_years": 1,
                    "credit_history_years": 2
                }
                """)
                .expectedScore(520)
                .build());

        return testData;
    }

    public void resetSandboxData(String clientId) {
        log.info("Resetting sandbox data for client: {}", clientId);
        // Implementation would reset any test data, clear caches, etc.
    }
}
