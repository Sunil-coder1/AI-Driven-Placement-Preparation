package com.placement.preparation.config;

import com.placement.preparation.security.GoogleOAuth2SuccessHandler;
import com.placement.preparation.security.JwtAuthenticationFilter;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.oauth2.client.registration.ClientRegistrationRepository;
import org.springframework.security.oauth2.client.web.DefaultOAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.client.web.OAuth2AuthorizationRequestResolver;
import org.springframework.security.oauth2.core.endpoint.OAuth2AuthorizationRequest;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

import java.util.Map;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    private final GoogleOAuth2SuccessHandler googleOAuth2SuccessHandler;

    public SecurityConfig(
            JwtAuthenticationFilter jwtAuthenticationFilter,
            GoogleOAuth2SuccessHandler googleOAuth2SuccessHandler) {

        this.jwtAuthenticationFilter =
                jwtAuthenticationFilter;

        this.googleOAuth2SuccessHandler =
                googleOAuth2SuccessHandler;
    }
    @Bean
public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration configuration = new CorsConfiguration();

    configuration.setAllowedOrigins(
            List.of("http://localhost:5173")
    );

    configuration.setAllowedMethods(
            List.of("GET", "POST", "PUT", "DELETE", "OPTIONS", "PATCH")
    );

    configuration.setAllowedHeaders(
            List.of("Authorization", "Content-Type", "Accept")
    );

    configuration.setAllowCredentials(true);

    UrlBasedCorsConfigurationSource source =
            new UrlBasedCorsConfigurationSource();

    source.registerCorsConfiguration("/**", configuration);

    return source;
}

    @Bean
    public OAuth2AuthorizationRequestResolver
    authorizationRequestResolver(
            ClientRegistrationRepository clientRegistrationRepository) {

        DefaultOAuth2AuthorizationRequestResolver
                defaultResolver =
                new DefaultOAuth2AuthorizationRequestResolver(
                        clientRegistrationRepository,
                        "/oauth2/authorization"
                );

        return new OAuth2AuthorizationRequestResolver() {

            @Override
            public OAuth2AuthorizationRequest resolve(
                    jakarta.servlet.http.HttpServletRequest request) {

                OAuth2AuthorizationRequest authorizationRequest =
                        defaultResolver.resolve(request);

                return addSelectAccountPrompt(
                        authorizationRequest
                );
            }

            @Override
            public OAuth2AuthorizationRequest resolve(
                    jakarta.servlet.http.HttpServletRequest request,
                    String registrationId) {

                OAuth2AuthorizationRequest authorizationRequest =
                        defaultResolver.resolve(
                                request,
                                registrationId
                        );

                return addSelectAccountPrompt(
                        authorizationRequest
                );
            }

            private OAuth2AuthorizationRequest
            addSelectAccountPrompt(
                    OAuth2AuthorizationRequest authorizationRequest) {

                if (authorizationRequest == null) {
                    return null;
                }

                return OAuth2AuthorizationRequest
                        .from(authorizationRequest)
                        .additionalParameters(
                                Map.of(
                                        "prompt",
                                        "select_account"
                                )
                        )
                        .build();
            }
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            OAuth2AuthorizationRequestResolver
                    authorizationRequestResolver)
            throws Exception {

        http
        .cors(
                cors -> cors.configurationSource(
                        corsConfigurationSource()
                )
        )

        .csrf(
                AbstractHttpConfigurer::disable
        )

                .formLogin(
                        AbstractHttpConfigurer::disable
                )

                .httpBasic(
                        AbstractHttpConfigurer::disable
                )

                .oauth2Login(oauth2 ->
                        oauth2
                                .authorizationEndpoint(
                                        authorization ->
                                                authorization
                                                        .authorizationRequestResolver(
                                                                authorizationRequestResolver
                                                        )
                                )
                                .successHandler(
                                        googleOAuth2SuccessHandler
                                )
                )
                .exceptionHandling(exception ->
        exception.defaultAuthenticationEntryPointFor(
                (request, response, authException) ->
                        response.sendError(
                                jakarta.servlet.http.HttpServletResponse.SC_UNAUTHORIZED,
                                "Authentication required"
                        ),
                request -> request.getServletPath().startsWith("/api/")
        )
)

                .authorizeHttpRequests(auth ->
                        auth
                                .requestMatchers(
                                        "/api/students",
                                        "/api/students/",
                                        "/api/students/login",
                                        "/api/students/register",
                                        "/api/students/forgot-password",
                                        "/api/students/reset-password",
                                        "/api/job-demand",
                                        "/oauth2/**",
                                        "/login/**",
                                        "/error"
                                )
                                .permitAll()

                                .anyRequest()
                                .authenticated()
                )

                .sessionManagement(session ->
                        session.sessionCreationPolicy(
                                SessionCreationPolicy.STATELESS
                        )
                )

                .addFilterBefore(
                        jwtAuthenticationFilter,
                        UsernamePasswordAuthenticationFilter.class
                );

        return http.build();
    }
}