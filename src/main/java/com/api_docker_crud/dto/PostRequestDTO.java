package com.api_docker_crud.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PostRequestDTO(

        // O nome não pode ser nulo ou ter apenas espaços em branco
        @NotBlank(message = "O título é obrigatório.")
        String title,

        // Deve ser um formato de e-mail válido e não pode ser vazio
        @NotBlank(message = "O conteúdo é obrigatório.")
        String content

) {
}