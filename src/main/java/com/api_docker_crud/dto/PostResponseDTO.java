package com.api_docker_crud.dto;

import com.api_docker_crud.model.Post;

public record PostResponseDTO(Long id, String title, String content, UserResponseDTO author) {

    // Construtor auxiliar para mapear a Entity (Model) para o DTO
    public PostResponseDTO(Post post){
        // Mapeia os campos da Entity para os campos do DTO.
        this(post.getId(), post.getTitle(), post.getContent(), new UserResponseDTO(post.getAuthor()));
    }
}