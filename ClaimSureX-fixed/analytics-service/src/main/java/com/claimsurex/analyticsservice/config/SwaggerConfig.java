package com.claimsurex.analyticsservice.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI analyticsServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Analytics Service API")
                        .description(
                                "Module 2.8 — Claims Analytics " +
                                        "and Reporting Microservice " +
                                        "for ClaimSureX Insurance System")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("ClaimSureX Team")));
    }

}