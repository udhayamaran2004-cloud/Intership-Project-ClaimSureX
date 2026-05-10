package com.claiminsight.gateway.config;

import com.claiminsight.gateway.security.JwtSecurityContextRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.server.SecurityWebFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.reactive.CorsConfigurationSource;
import org.springframework.web.cors.reactive.UrlBasedCorsConfigurationSource;
import reactor.core.publisher.Mono;

import java.util.List;

@Configuration
@EnableWebFluxSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    // NOTE: Do NOT inject JwtAuthManager here — setting authenticationManager()
    // on ServerHttpSecurity creates an extra AuthenticationWebFilter that intercepts
    // ALL requests and returns 403 even on permitAll() paths when no token is present.
    // The JwtSecurityContextRepository already calls JwtAuthManager internally.
    private final JwtSecurityContextRepository jwtSecurityContextRepository;

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));   // tighten in production
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setExposedHeaders(List.of("Authorization"));
        config.setAllowCredentials(true);
        config.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public SecurityWebFilterChain securityWebFilterChain(ServerHttpSecurity http) {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .formLogin(ServerHttpSecurity.FormLoginSpec::disable)
                .httpBasic(ServerHttpSecurity.HttpBasicSpec::disable)
                // Only set context repository — do NOT call .authenticationManager() here
                .securityContextRepository(jwtSecurityContextRepository)
                .authorizeExchange(auth -> auth
                        // ── Public ──────────────────────────────────────────────────────
                        .pathMatchers("/api/auth/**").permitAll()
                        .pathMatchers("/actuator/health", "/actuator/info").permitAll()
                        .pathMatchers(HttpMethod.GET, "/*/api-docs/**", "/*/swagger-ui/**").permitAll()

                        // ── Policies & Coverages (Insurance Admin / Agent / Customer) ───
                        .pathMatchers("/api/policies/**", "/api/coverages/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_AGENT", "ROLE_CUSTOMER")

                        // ── FNOL Claims & Documents (all front-office roles) ─────────────
                        .pathMatchers("/api/fnol/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_AGENT",
                                "ROLE_ADJUSTER", "ROLE_INVESTIGATOR", "ROLE_CUSTOMER")

                        // ── Assessments / Investigations / Tasks / Claim Summary ────────
                        // Adjusters and Investigators handle operational work
                        .pathMatchers("/api/assessments/**", "/api/investigations/**",
                                      "/api/adjuster-tasks/**", "/api/claims/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_ADJUSTER", "ROLE_INVESTIGATOR")

                        // ── Adjudications (decision authority - Manager / Adjuster) ─────
                        .pathMatchers("/api/adjudications/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_ADJUSTER")

                        // ── Settlements / Payments / Recoveries ─────────────────────────
                        .pathMatchers("/api/settlements/**", "/api/payments/**",
                                      "/api/recoveries/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_ADJUSTER")

                        // ── Fraud Checks / Compliance / Fraud Summary ───────────────────
                        // Investigators run fraud detection and KYC/AML
                        .pathMatchers("/api/fraud-checks/**", "/api/compliance-records/**",
                                      "/api/fraud/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_INVESTIGATOR")

                        // ── Analytics & KPIs (everyone except Customer) ─────────────────
                        .pathMatchers("/api/analytics/**").hasAnyAuthority(
                                "ROLE_ADMIN", "ROLE_MANAGER", "ROLE_AGENT",
                                "ROLE_ADJUSTER", "ROLE_INVESTIGATOR")

                        // ── Notifications (all authenticated users) ─────────────────────
                        .pathMatchers("/api/notifications/**").authenticated()

                        // ── Audit Logs (Admin only) ─────────────────────────────────────
                        .pathMatchers("/api/audit/**").hasAuthority("ROLE_ADMIN")

                        // ── Catch-all ───────────────────────────────────────────────────
                        .anyExchange().authenticated()
                )
                .exceptionHandling(ex -> ex
                        // Return 401 instead of redirect for unauthenticated requests
                        .authenticationEntryPoint((exchange, e) -> Mono.fromRunnable(() ->
                                exchange.getResponse().setStatusCode(HttpStatus.UNAUTHORIZED)))
                        // Return 403 for authenticated users lacking the required role
                        .accessDeniedHandler((exchange, e) -> Mono.fromRunnable(() ->
                                exchange.getResponse().setStatusCode(HttpStatus.FORBIDDEN)))
                )
                .build();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
