package com.api_docker_crud.repository;

import com.api_docker_crud.model.Task;
import com.api_docker_crud.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {

    Page<Task> findByOwner(User owner, Pageable pageable);

    Optional<Task> findByIdAndOwner(Long id, User owner);

}