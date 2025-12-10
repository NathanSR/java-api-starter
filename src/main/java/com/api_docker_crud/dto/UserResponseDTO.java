package com.api_docker_crud.dto;

import com.api_docker_crud.model.User;

public record UserResponseDTO(Long id, String name, String email) {

    // Construtor auxiliar para mapear a Entity (Model) para o DTO
    public UserResponseDTO(User user){
        // Mapeia os campos da Entity para os campos do DTO.
        this(user.getId(), user.getName(), user.getEmail());
    }
}