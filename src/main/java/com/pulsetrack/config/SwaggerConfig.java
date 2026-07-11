package com.pulsetrack.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        final String securitySchemeName = "bearerAuth";
        return new OpenAPI()
                .addSecurityItem(new SecurityRequirement().addList(securitySchemeName))
                .components(
                    new Components()
                        .addSecuritySchemes(securitySchemeName,
                            new SecurityScheme()
                                .name(securitySchemeName)
                                .type(SecurityScheme.Type.HTTP)
                                .scheme("bearer")
                                .bearerFormat("JWT")
                                .description("Enter your valid JWT token to authenticate.")
                        )
                )
                .info(new Info()
                        .title("PulseTrack API")
                        .version("1.0")
                        .description("API Documentation for PulseTrack (Monitoring Platform). Provides endpoints to manage uptime monitoring, track incidents, and view dashboards.")
                        .contact(new Contact().name("PulseTrack Support").email("support@pulsetrack.com"))
                        .license(new License().name("Apache 2.0").url("http://springdoc.org")));
    }
}
