package com.api_docker_crud.dto;

import com.api_docker_crud.model.Task;

public record TaskResponseDTO(
        Long id,
        String description, Boolean completed, UserResponseDTO owner) {

    // Construtor auxiliar para mapear a Entity (Model) para o DTO
    public TaskResponseDTO(Task task) {
        // Mapeia os campos da Entity para os campos do DTO.
        this(
                task.getId(),
                task.getDescription(),
                task.isCompleted(),
                new UserResponseDTO(task.getOwner()))
        ;
    }
}