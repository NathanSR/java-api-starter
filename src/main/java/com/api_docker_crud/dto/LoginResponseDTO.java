package com.api_docker_crud.dto;

/**
 * DTO para enviar o token gerado de volta ao cliente.
 */
public record LoginResponseDTO(String token) {
}
