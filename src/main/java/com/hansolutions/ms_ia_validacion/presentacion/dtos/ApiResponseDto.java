package com.hansolutions.ms_ia_validacion.presentacion.dtos;

import java.time.LocalDateTime;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDto<T> {

    private LocalDateTime timestamp;
    private int status;
    private T message;
    private String path;

    public static <T> ApiResponseDto<T> ok(T message, String path) {
        return new ApiResponseDto<>(
                LocalDateTime.now(),
                200,
                message,
                path);
    }
}