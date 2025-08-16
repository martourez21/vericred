package com.vericred.creditscore_check.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeIn;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Contact;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.info.License;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Credit Scoring API",
                version = "v1",
                description = "Production-grade credit scoring API with subscription-based access",
                contact = @Contact(name = "API Support", email = "support@creditapi.com"),
                license = @License(name = "Proprietary")
        ),
        security = @SecurityRequirement(name = "HMAC-Auth")
)
@SecurityScheme(
        name = "HMAC-Auth",
        type = SecuritySchemeType.APIKEY,
        in = SecuritySchemeIn.HEADER,
        paramName = "Authorization",
        description = "HMAC-based authentication using API key and signature"
)
public class OpenAPIConfig {
}