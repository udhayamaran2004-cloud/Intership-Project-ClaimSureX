package com.claimsurex.policyservice.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Swagger / OpenAPI configuration for the Policy Service.
 *
 * <p>Configures the global API metadata shown at the top of
 * the Swagger UI page — title, version, description, contact
 * and license information.</p>
 *
 * <p>Swagger UI is accessible at:
 * <pre>
 *   http://localhost:8081/swagger-ui.html
 * </pre>
 * </p>
 *
 * <p>Raw OpenAPI JSON spec is accessible at:
 * <pre>
 *   http://localhost:8081/api-docs
 * </pre>
 * </p>
 */
@Configuration
public class SwaggerConfig {

    /**
     * Configures the global OpenAPI metadata for Swagger UI.
     *
     * @return configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI policyServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ClaimSureX — Policy & Coverage Management API")
                        .description(
                                "REST API for managing insurance policies and coverages. " +
                                        "Supports full CRUD operations for Policy and Coverage resources. " +
                                        "Part of the ClaimSureX Insurance Claims Management System."
                        )
                        .version("v1.0.0")
                        .contact(new Contact()
                                .name("ClaimSureX Development Team")
                                .email("dev@claimsurex.com")
                        )
                        .license(new License()
                                .name("Internal Use Only")
                        )
                );
    }
}
