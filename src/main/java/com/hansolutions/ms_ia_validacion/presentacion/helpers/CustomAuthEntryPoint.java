package com.hansolutions.ms_ia_validacion.presentacion.helpers;

import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.oauth2.core.OAuth2AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;

import com.hansolutions.ms_ia_validacion.presentacion.dtos.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAuthEntryPoint implements AuthenticationEntryPoint {

    @Override
    public void commence(HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException authException) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        String message = "Autenticación requerida";
        System.out.println("❌ ERROR JWT: " + authException.getMessage());
        if (authException instanceof OAuth2AuthenticationException oae) {
            String desc = oae.getError().getDescription();
            if (desc != null && desc.toLowerCase().contains("expired")) {
                message = "El token ha expirado";
            } else {
                message = "Token inválido";
            }
        }

        ApiResponseDto<String> body = new ApiResponseDto<>(
                LocalDateTime.now(),
                HttpStatus.UNAUTHORIZED.value(),
                message,
                request.getRequestURI());

        String json = """
                {
                  "timestamp":"%s",
                  "status":%d,
                  "message":"%s",
                  "path":"%s"
                }
                """.formatted(
                body.getTimestamp().toString(),
                body.getStatus(),
                body.getMessage().replace("\"", "'"),
                body.getPath());

        response.getWriter().write(json);
        response.getWriter().flush(); // 👈 en lugar de flushBuffer()
    }
}
