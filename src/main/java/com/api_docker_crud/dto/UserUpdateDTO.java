package com.api_docker_crud.dto;

// Usamos Record, mas poderia ser uma classe normal.
public record UserUpdateDTO(
        String name,
        String email
) {
    // Nota: Campos sem anotações de validação, pois a ausência é permitida.
}