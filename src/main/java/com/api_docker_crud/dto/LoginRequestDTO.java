package com.api_docker_crud.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LoginRequestDTO(

        @Email(message = "Formato de e-mail inválido.")
        @NotBlank(message = "O Email é obrigatório.")
        String email,

        @NotBlank(message = "A senha é obrigatório.")
        @Size(min = 6, max = 20, message = "A senha deve ter entre 6 e 20 caracteres.")
        String password

) {
}