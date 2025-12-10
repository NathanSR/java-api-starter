package com.api_docker_crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TaskRequestDTO(

        // O nome não pode ser nulo ou ter apenas espaços em branco
        @NotBlank(message = "A descrição é obrigatória.")
        String description,

        // Deve ser um formato de e-mail válido e não pode ser vazio
        @NotNull(message = "O estado de completado é obrigatório.")
        Boolean completed

) {
}