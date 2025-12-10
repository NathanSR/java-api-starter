package com.api_docker_crud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UserRequestDTO(

        // O nome não pode ser nulo ou ter apenas espaços em branco
        @NotBlank(message = "O nome é obrigatório.")
        String name,

        // Deve ser um formato de e-mail válido e não pode ser vazio
        @Email(message = "Formato de e-mail inválido.")
        @NotBlank(message = "O e-mail é obrigatório.")
        String email,

        // A senha deve ter entre 6 e 20 caracteres
        @Size(min = 6, max = 20, message = "A senha deve ter entre 6 e 20 caracteres.")
        String password
) {}