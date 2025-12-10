package com.api_docker_crud.repository;

import com.api_docker_crud.model.Post;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface PostRepository extends JpaRepository<Post, Long> {
    // Só de fazer isso, já temos um CRUD completo de banco de dados!
    // Se precisar buscar por email, basta declarar:
    // User findByEmail(String email);
}