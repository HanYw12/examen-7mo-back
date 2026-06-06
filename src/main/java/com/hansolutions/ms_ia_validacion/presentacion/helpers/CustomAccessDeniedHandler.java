package com.hansolutions.ms_ia_validacion.presentacion.helpers;


import java.io.IOException;
import java.time.LocalDateTime;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;

import com.hansolutions.ms_ia_validacion.presentacion.dtos.ApiResponseDto;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

@Component
public class CustomAccessDeniedHandler implements AccessDeniedHandler {

        @Override
        public void handle(HttpServletRequest request,
                        HttpServletResponse response,
                        AccessDeniedException accessDeniedException) throws IOException {

                response.setStatus(HttpServletResponse.SC_FORBIDDEN);
                response.setContentType("application/json");

                ApiResponseDto<String> body = new ApiResponseDto<>(
                                LocalDateTime.now(),
                                HttpStatus.FORBIDDEN.value(),
                                "No tiene el rol o permiso necesario para acceder a este recurso",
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
