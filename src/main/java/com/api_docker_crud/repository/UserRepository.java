package com.api_docker_crud.repository;

import com.api_docker_crud.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Repository;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Só de fazer isso, já temos um CRUD completo de banco de dados!
    // Se precisar buscar por email, basta declarar:
     UserDetails findByEmail(String email);
}