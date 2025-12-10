package com.api_docker_crud.dto;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorMessageDTO(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        List<String> fields // Útil para erros de validação (@Valid)
) {
    public ErrorMessageDTO(int status, String error, String message) {
        this(LocalDateTime.now(), status, error, message, null);
    }
}