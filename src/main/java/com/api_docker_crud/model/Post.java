package com.api_docker_crud.model;

import jakarta.persistence.*; // Importa as anotações JPA
import lombok.Data; // Cria Getters/Setters/ToString sozinho

@Entity
@Data
public class Post {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false) // Não aceita nulo
    private String title;

    private String content;

    // Relacionamento: Muitos Posts pertencem a Um Usuário
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false) // Cria uma coluna 'user_id' na tabela de posts
    private User author;
}