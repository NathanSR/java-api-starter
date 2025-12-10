package com.api_docker_crud.infra.exception;

import com.api_docker_crud.dto.ErrorMessageDTO;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // 1. Captura erros de validação (ex: @NotBlank falhando no DTO)
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorMessageDTO> handleResourceNotFound(ResourceNotFoundException ex) {
        ErrorMessageDTO error = new ErrorMessageDTO(
                HttpStatus.NOT_FOUND.value(),
                "Recurso não encontrado",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    // 2. Captura sua exceção personalizada de "Recurso Não Encontrado"
    @ExceptionHandler(AccessForbiddenException.class)
    public ResponseEntity<ErrorMessageDTO> handleAccessForbidden(AccessForbiddenException ex) {
        ErrorMessageDTO error = new ErrorMessageDTO(
                HttpStatus.FORBIDDEN.value(),
                "Acesso Proibido",
                ex.getMessage()
        );
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }
}