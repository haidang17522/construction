package com.construction.config.security;

import com.construction.config.properties.SecurityWhitelistProperties;
import com.construction.config.security.filter.JwtAuthFilter;
import com.construction.config.security.filter.RouteExistsFilter;
import com.construction.config.security.filter.TraceRequestFilter;
import jakarta.servlet.DispatcherType;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.security.web.context.SecurityContextHolderFilter;
import org.springframework.web.cors.CorsConfigurationSource;

import java.util.ArrayList;
import java.util.List;

@Slf4j
@Configuration
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {
    @Value("${app.security.enabled:true}")
    private boolean securityEnabled;

    @Value("${app.instance-code:'NULL'}")
    private String instanceCode;

    @Value("${app.security.hsts.max-age-in-seconds:31536000}")
    private long maxAgeInSeconds;

    private final JwtAuthFilter jwtAuthFilter;
    private final TraceRequestFilter traceRequestFilter;
    private final RouteExistsFilter routeExistsFilter;
    private final RbacAuthorizationFilter rbacAuthorizationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;
    private final SecurityWhitelistProperties whitelistProperties;
    /**
     * Configures the HTTP security filter chain.
     *
     * @param http                    The {@link HttpSecurity} object to configure.
     * @param corsConfigurationSource The source for CORS policies defined in {@link CorsConfig}.
     * @return The finalized {@link SecurityFilterChain}.
     * @throws Exception if an error occurs during configuration.
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http, CorsConfigurationSource corsConfigurationSource) throws Exception {
        http.headers(headers -> headers
                .contentSecurityPolicy(Customizer.withDefaults())
        );
        if (!securityEnabled) {
            // tắt hoàn toàn security
            http.authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
                    .csrf(AbstractHttpConfigurer::disable)
                    .cors(cors -> cors.configurationSource(corsConfigurationSource));
            return http.build();
        }

        final List<String> whiteList = new ArrayList<>();
        whiteList.addAll(whitelistProperties.getWhitelistToken());
        whiteList.addAll(whitelistProperties.getWhitelistApiKey());
        final List<String> monitoringWhitelistEndpoints = whitelistProperties.getMonitoringWhitelistEndpoints();

        // security enabled
        http.csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(auth -> auth
                        .dispatcherTypeMatchers(DispatcherType.ASYNC).permitAll()
                        .requestMatchers(
                                whiteList.toArray(new String[0])
                        ).permitAll()
                        .requestMatchers(monitoringWhitelistEndpoints.toArray(new String[0])).permitAll()
                        .anyRequest().authenticated()
                )
                .addFilterBefore(traceRequestFilter, SecurityContextHolderFilter.class)
                .addFilterBefore(jwtAuthFilter, UsernamePasswordAuthenticationFilter.class)
                .addFilterBefore(routeExistsFilter, JwtAuthFilter.class)
                .addFilterAfter(rbacAuthorizationFilter, JwtAuthFilter.class)
                .cors(cors -> cors.configurationSource(corsConfigurationSource))
                .exceptionHandling(e ->
                        e.authenticationEntryPoint(jwtAuthenticationEntryPoint)
                )
                .headers(headers -> headers
                        .httpStrictTransportSecurity(hsts -> hsts
                                .maxAgeInSeconds(maxAgeInSeconds)
                                .includeSubDomains(true)
                                .preload(true)
                        ));

        return http.build();
    }
}
