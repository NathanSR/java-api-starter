package com.api_docker_crud.dto;

// Usamos Record, mas poderia ser uma classe normal.
public record TaskUpdateDTO(
        String description,
        Boolean completed
) {
    // Nota: Campos sem anotações de validação, pois a ausência é permitida.
}