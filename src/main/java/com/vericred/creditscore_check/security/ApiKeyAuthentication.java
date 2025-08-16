package com.vericred.creditscore_check.security;

import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.GrantedAuthority;

import java.util.Collection;
import java.util.Collections;

public class ApiKeyAuthentication extends AbstractAuthenticationToken {

    private final String clientId;
    private final String tier;

    public ApiKeyAuthentication(String clientId, String tier) {
        super(Collections.emptyList());
        this.clientId = clientId;
        this.tier = tier;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() {
        return null;
    }

    @Override
    public Object getPrincipal() {
        return clientId;
    }

    public String getClientId() {
        return clientId;
    }

    public String getTier() {
        return tier;
    }
}