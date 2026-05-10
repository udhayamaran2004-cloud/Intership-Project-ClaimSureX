package com.claimsurex.notificationservice.configuration;

import org.springframework.boot.actuate.web.exchanges.HttpExchangeRepository;
import org.springframework.boot.actuate.web.exchanges.InMemoryHttpExchangeRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration class for HTTP Exchange tracking via Spring Boot Actuator.
 *
 * <p>Enables the {@code /actuator/httpexchanges} endpoint which records
 * the last 100 HTTP requests and responses made to this service.</p>
 *
 * <p>Useful for monitoring and debugging — you can see exactly what
 * requests came in, what status codes were returned, and how long
 * each request took.</p>
 *
 * <p>The {@link InMemoryHttpExchangeRepository} stores exchanges in memory
 * only — data is lost when the application restarts. This is acceptable
 * for development and internship-level monitoring.</p>
 *
 * <p>To view recorded exchanges, hit this URL while the app is running:
 * <pre>
 *   GET http://localhost:8094/actuator/httpexchanges
 * </pre>
 * </p>
 */
@Configuration
public class HttpTraceConfig {

    /**
     * Registers an in-memory HTTP exchange repository.
     * Required for the {@code /actuator/httpexchanges} endpoint to work.
     *
     * @return {@link InMemoryHttpExchangeRepository} that stores last 100 exchanges
     */
    @Bean
    public HttpExchangeRepository httpExchangeRepository() {
        return new InMemoryHttpExchangeRepository();
    }
}