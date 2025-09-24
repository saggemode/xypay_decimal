package com.xypay.account.config;

import com.xypay.account.security.JwtAuthenticationEntryPoint;
import com.xypay.account.security.JwtAuthenticationFilter;
import com.xypay.account.security.AccountPermissionEvaluator;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.expression.method.DefaultMethodSecurityExpressionHandler;
import org.springframework.security.access.expression.method.MethodSecurityExpressionHandler;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.Arrays;
import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity(prePostEnabled = true)
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final AccountPermissionEvaluator accountPermissionEvaluator;

    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(authz -> authz
                // Public endpoints
                .requestMatchers("/api/v1/accounts/health", 
                               "/api/v1/sub-accounts/health",
                               "/api/v1/account-limits/health",
                               "/api/v1/account-holds/health",
                               "/api/v1/balances/health",
                               "/api/v1/account-lifecycle/health",
                               "/actuator/**",
                               "/swagger-ui/**",
                               "/v3/api-docs/**").permitAll()
                
                // Account management endpoints
                .requestMatchers("POST", "/api/v1/accounts").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER_SERVICE")
                .requestMatchers("GET", "/api/v1/accounts").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "AUDITOR")
                .requestMatchers("GET", "/api/v1/accounts/{id}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER_SERVICE", "CUSTOMER")
                .requestMatchers("PUT", "/api/v1/accounts/{id}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                .requestMatchers("PUT", "/api/v1/accounts/{id}/close").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                .requestMatchers("PUT", "/api/v1/accounts/{id}/freeze").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                .requestMatchers("PUT", "/api/v1/accounts/{id}/unfreeze").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                
                // Sub-account endpoints
                .requestMatchers("POST", "/api/v1/sub-accounts").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("GET", "/api/v1/sub-accounts/{id}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("GET", "/api/v1/sub-accounts/parent/{parentAccountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("PUT", "/api/v1/sub-accounts/{id}/close").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                
                // Account limits endpoints
                .requestMatchers("GET", "/api/v1/account-limits/account/{accountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("POST", "/api/v1/account-limits/account/{accountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                .requestMatchers("PUT", "/api/v1/account-limits/{limitId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                .requestMatchers("DELETE", "/api/v1/account-limits/{limitId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER")
                .requestMatchers("GET", "/api/v1/account-limits/exceeded").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE", "AUDITOR")
                .requestMatchers("GET", "/api/v1/account-limits/expiring").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                
                // Account holds endpoints
                .requestMatchers("GET", "/api/v1/account-holds/account/{accountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("POST", "/api/v1/account-holds/account/{accountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                .requestMatchers("PUT", "/api/v1/account-holds/{holdId}/release").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                .requestMatchers("GET", "/api/v1/account-holds/expired").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                .requestMatchers("GET", "/api/v1/account-holds/expiring").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                
                // Balance endpoints
                .requestMatchers("GET", "/api/v1/balances/account/{accountId}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "CUSTOMER")
                .requestMatchers("PUT", "/api/v1/balances/account/{accountId}/credit").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "TREASURY")
                .requestMatchers("PUT", "/api/v1/balances/account/{accountId}/debit").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "TREASURY")
                .requestMatchers("PUT", "/api/v1/balances/account/{accountId}/hold").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                .requestMatchers("PUT", "/api/v1/balances/account/{accountId}/release-hold").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "COMPLIANCE")
                
                // Lifecycle endpoints
                .requestMatchers("GET", "/api/v1/account-lifecycle/accounts/{accountId}/events").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "AUDITOR", "CUSTOMER")
                .requestMatchers("GET", "/api/v1/account-lifecycle/events/type/{eventType}").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "AUDITOR")
                .requestMatchers("GET", "/api/v1/account-lifecycle/analytics/**").hasAnyRole("ADMIN", "ACCOUNT_MANAGER", "AUDITOR", "ANALYST")
                
                // All other requests require authentication
                .anyRequest().authenticated()
            )
            .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
            .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(List.of("*"));
        configuration.setAllowedMethods(Arrays.asList("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(Arrays.asList("*"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authConfig) throws Exception {
        return authConfig.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public MethodSecurityExpressionHandler methodSecurityExpressionHandler() {
        DefaultMethodSecurityExpressionHandler expressionHandler = new DefaultMethodSecurityExpressionHandler();
        expressionHandler.setPermissionEvaluator(accountPermissionEvaluator);
        return expressionHandler;
    }
}
