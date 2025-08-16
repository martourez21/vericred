package com.vericred.creditscore_check.service.usecase;

import com.vericred.creditscore_check.dto.ApiKeyRequest;
import com.vericred.creditscore_check.dto.ApiKeyResponse;
import com.vericred.creditscore_check.dto.CreditScoreRequest;
import com.vericred.creditscore_check.dto.CreditScoreResponse;
import com.vericred.creditscore_check.model.ApiKey;

import java.util.Optional;

public interface CreditScoringService {

    CreditScoreResponse calculateCreditScore(CreditScoreRequest request, String clientId);
}
