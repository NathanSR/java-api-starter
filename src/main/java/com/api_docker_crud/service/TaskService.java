package com.api_docker_crud.service;

import com.api_docker_crud.dto.*;
import com.api_docker_crud.dto.TaskResponseDTO;
import com.api_docker_crud.infra.exception.AccessForbiddenException;
import com.api_docker_crud.infra.exception.ResourceNotFoundException;
import com.api_docker_crud.model.Task;
import com.api_docker_crud.model.User;
import com.api_docker_crud.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class TaskService {

    @Autowired // Injeção de Dependência: O Spring traz o repository pronto pra cá
    private TaskRepository repository;

    @Autowired
    private UserService userService;

    // Listar todos
    public Page<TaskResponseDTO> findAll(Pageable pageable, User owner) {
        return repository.findByOwner(owner, pageable)
                .map(TaskResponseDTO::new);
    }

    // Criar novo (com uma validação simples)
    public TaskResponseDTO save(TaskRequestDTO data, User owner) {

        Task newTask = new Task();
        newTask.setDescription(data.description());
        newTask.setCompleted(data.completed());
        newTask.setOwner(owner);

        Task savedTask = repository.save(newTask);

        return new TaskResponseDTO(savedTask); // Retorna o DTO de Resposta
    }

    // Buscar por ID
    public TaskResponseDTO findById(Long id, User owner) {
        Task task = repository.findByIdAndOwner(id, owner)
                .orElseThrow(() -> new ResourceNotFoundException("Tarefa não encontrada ou você não tem acesso a ela."));

        return new TaskResponseDTO(task);
    }

    // Atualizar por ID
    public TaskResponseDTO update(Long id, TaskUpdateDTO taskDetails, User owner) {
        // 1. Busca a Task, lançando 404 se não for encontrada
        Task existingTask = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task não encontrada."));

        // 2. VERIFICAÇÃO DE AUTORIZAÇÃO (Regra de posse)
        if (!existingTask.getOwner().getId().equals(owner.getId())) {
            // Lança 403 Forbidden
            throw new AccessForbiddenException("Você não tem permissão para atualizar esta task.");
        }

        // 3. Lógica de update
        if (taskDetails.description() != null) {
            existingTask.setDescription(taskDetails.description());
        }
        // NOTA: Para booleanos (completed), é melhor verificar o 'null' no DTO, mas a lógica está ok aqui.
        if (taskDetails.completed() != null) {
            existingTask.setCompleted(taskDetails.completed());
        }

        Task updatedTask = repository.save(existingTask);
        return new TaskResponseDTO(updatedTask); // Retorna DTO
    }

    // Deletar
    public void delete(Long id, User owner) {
        Task taskToDelete = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Task não encontrado."));

        // 1. VERIFICAÇÃO DE AUTORIZAÇÃO: O usuário logado é o autor do task?
        if (!taskToDelete.getOwner().getId().equals(owner.getId())) {
            throw new AccessDeniedException("Você não tem permissão para deletar este task.");
        }

        // 2. Se a verificação passou, deletamos.
        repository.deleteById(id);
    }
}