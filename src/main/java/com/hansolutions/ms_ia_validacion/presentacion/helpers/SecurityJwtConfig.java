package com.hansolutions.ms_ia_validacion.presentacion.helpers;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.annotation.Order;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfigurationSource;

@Configuration
@EnableMethodSecurity
public class SecurityJwtConfig {

        // 👉 Lee el valor del switch desde application.yml
        // @Value("${app.security-enabled:true}")
        // private boolean securityEnabled;
        @Autowired
        private CustomAuthEntryPoint customAuthEntryPoint;

        @Autowired
        private CustomAccessDeniedHandler customAccessDeniedHandler;

        @Bean
        @Order(2)
        SecurityFilterChain api(HttpSecurity http, JwtAuthenticationConverter jwtConv, CorsConfigurationSource cors)
                        throws Exception {

                // Config común: desactiva CSRF (para APIs)
                http.csrf(csrf -> csrf.disable()).cors(corsCfg -> corsCfg.configurationSource(cors));
                // 🔒 Modo seguro: aplica JWT
                return http
                                .authorizeHttpRequests(reg -> reg
                                                .requestMatchers(
                                                                "/v3/api-docs/**",
                                                                "/swagger-ui.html",
                                                                "/swagger-ui/**")
                                                .permitAll()
                                                .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/auth/signin").permitAll()
                                                .requestMatchers(HttpMethod.POST, "/auth/validate").permitAll()
                                                .anyRequest().authenticated())
                                .exceptionHandling(ex -> ex

                                                .accessDeniedHandler(customAccessDeniedHandler)
                                                .authenticationEntryPoint(customAuthEntryPoint))
                                .oauth2ResourceServer(o -> o
                                                .authenticationEntryPoint(customAuthEntryPoint)
                                                .jwt(j -> j.jwtAuthenticationConverter(jwtConv)))
                                .build();
        }

        @Bean
        @Order(1)
        public SecurityFilterChain websocketSecurity(HttpSecurity http) throws Exception {
                http
                                .securityMatcher("/ws/**")
                                .csrf(csrf -> csrf.disable())
                                .authorizeHttpRequests(auth -> auth.anyRequest().permitAll());

                return http.build();
        }
}