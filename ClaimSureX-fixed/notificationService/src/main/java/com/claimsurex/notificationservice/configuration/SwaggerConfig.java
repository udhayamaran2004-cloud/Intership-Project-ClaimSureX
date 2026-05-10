package com.claimsurex.notificationservice.configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for Swagger / OpenAPI documentation.
 *
 * <p>Configures the OpenAPI metadata displayed at the top of Swagger UI,
 * including the API title, description, and version.</p>
 *
 * <p>Swagger UI is accessible at:
 * <pre>
 *   GET http://localhost:8094/swagger-ui/index.html
 * </pre>
 * </p>
 */
@Configuration
public class SwaggerConfig {

    /**
     * Configures the OpenAPI documentation for the Notification Service.
     *
     * @return a configured {@link OpenAPI} instance
     */
    @Bean
    public OpenAPI notificationServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("ClaimSureX — Notification Service API")
                        .description("REST APIs for managing notifications and alerts " +
                                "for the ClaimSureX Insurance Claims Management System")
                        .version("1.0.0"));
    }
}
