package com.vericred.creditscore_check.config;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.cloud.vault.config.VaultProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.vault.authentication.TokenAuthentication;
import org.springframework.vault.client.VaultEndpoint;
import org.springframework.vault.core.VaultTemplate;
import org.springframework.vault.support.VaultToken;
import org.springframework.web.client.RestTemplate;

import java.net.URI;

@Configuration
@ConditionalOnProperty(name = "spring.cloud.vault.enabled", havingValue = "true")
@EnableConfigurationProperties(VaultProperties.class)
public class VaultConfig {

    private final VaultProperties vaultProperties;

    public VaultConfig(VaultProperties vaultProperties) {
        this.vaultProperties = vaultProperties;
    }

    @Bean
    public VaultTemplate vaultTemplate() {
        VaultEndpoint endpoint = VaultEndpoint.from(URI.create(vaultProperties.getUri()));
        return new VaultTemplate(endpoint, new TokenAuthentication(vaultProperties.getToken()));
    }
}
