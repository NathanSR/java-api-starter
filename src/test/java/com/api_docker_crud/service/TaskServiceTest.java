package com.api_docker_crud.service;

import com.api_docker_crud.dto.TaskRequestDTO;
import com.api_docker_crud.dto.TaskResponseDTO;
import com.api_docker_crud.dto.TaskUpdateDTO;
import com.api_docker_crud.infra.exception.AccessForbiddenException;
import com.api_docker_crud.infra.exception.ResourceNotFoundException;
import com.api_docker_crud.model.Task;
import com.api_docker_crud.model.User;
import com.api_docker_crud.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

// Usa a extensão do Mockito para inicializar os Mocks
@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    // Mock: Repositório falso, não acessa o banco de dados
    @Mock
    private TaskRepository repository;

    // InjectMocks: Instância real do Service, com o Mock injetado
    @InjectMocks
    private TaskService service;

    private User userOwner;
    private User userStranger; // Usuário sem permissão
    private Task task;
    private TaskRequestDTO taskRequestDTO;
    private TaskUpdateDTO taskUpdateDTO;

    // Executa antes de cada teste
    @BeforeEach
    void setup() {
        // 1. Dados Fictícios do Dono da Task
        userOwner = new User();
        userOwner.setId(1L);
        userOwner.setEmail("owner@test.com");

        // 2. Dados Fictícios de um Estranho
        userStranger = new User();
        userStranger.setId(99L);

        // 3. Task Original (Pertence ao userOwner)
        task = new Task();
        task.setId(20L);
        task.setDescription("Comprar pão e café");
        task.setCompleted(false);
        task.setOwner(userOwner);

        // 4. DTOs de Requisição
        taskRequestDTO = new TaskRequestDTO("Aprender testes unitários", false);
        taskUpdateDTO = new TaskUpdateDTO("Atualizar código", true);
    }

    // --- TESTES DE CRIAÇÃO (SAVE) ---

    @Test
    @DisplayName("Deve salvar uma nova Task com sucesso e retornar o DTO")
    void shouldSaveTaskSuccessfully() {
        // ARRANGE: Mockamos o save para retornar a task fictícia
        when(repository.save(any(Task.class))).thenReturn(task);

        // ACT: Chamamos o método save
        TaskResponseDTO result = service.save(taskRequestDTO, userOwner);

        // ASSERT: Verificamos o resultado e a interação com o Mock
        assertNotNull(result);
        assertEquals(task.getDescription(), result.description());
        assertEquals(task.isCompleted(), result.completed());

        // Verificamos que o método save do repositório foi chamado 1 vez
        verify(repository, times(1)).save(any(Task.class));
    }

    // --- TESTES DE BUSCA (FIND BY ID) ---

    @Test
    @DisplayName("Deve encontrar uma Task por ID e retornar o DTO")
    void shouldFindTaskByIdSuccessfully() {
        // ARRANGE: Mockamos o findById para retornar o Optional da task
        when(repository.findByIdAndOwner(20L, userOwner)).thenReturn(Optional.of(task));

        // ACT: Chamamos o findById
        TaskResponseDTO result = service.findById(20L, userOwner);

        // ASSERT: Verificamos se o resultado é o esperado
        assertNotNull(result);
        assertEquals(task.getId(), result.id());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao buscar Task inexistente")
    void shouldThrowExceptionWhenTaskNotFound() {
        // ARRANGE: Mockamos o findByIdAndOwner para retornar vazio
        when(repository.findByIdAndOwner(anyLong(), any(User.class))).thenReturn(Optional.empty());

        // ACT & ASSERT: Esperamos que ResourceNotFoundException seja lançada
        assertThrows(ResourceNotFoundException.class, () -> {
            service.findById(99L, userOwner);
        });
    }

    // --- TESTES DE ATUALIZAÇÃO (UPDATE) ---

    @Test
    @DisplayName("Deve atualizar a Task com sucesso quando o usuário for o dono")
    void shouldUpdateTaskSuccessfullyWhenUserIsOwner() {
        // ARRANGE
        // 1. Simula que o Post original foi encontrado
        when(repository.findById(20L)).thenReturn(Optional.of(task));
        // 2. Simula o Post após a atualização
        Task updatedTask = task;
        updatedTask.setDescription(taskUpdateDTO.description());
        updatedTask.setCompleted(taskUpdateDTO.completed());
        when(repository.save(any(Task.class))).thenReturn(updatedTask);

        // ACT
        TaskResponseDTO result = service.update(20L, taskUpdateDTO, userOwner);

        // ASSERT
        assertNotNull(result);
        // Verifica se a descrição foi atualizada
        assertEquals(taskUpdateDTO.description(), result.description());
        // Verifica se o completed foi atualizado
        assertTrue(result.completed());
    }

    @Test
    @DisplayName("Deve lançar AccessForbiddenException ao tentar atualizar Task de outro usuário")
    void shouldThrowExceptionWhenUserTriesToUpdateOthersTask() {
        // ARRANGE
        when(repository.findById(20L)).thenReturn(Optional.of(task)); // Task encontrada

        // ACT & ASSERT: Tenta atualizar com o userStranger
        assertThrows(AccessForbiddenException.class, () -> {
            service.update(20L, taskUpdateDTO, userStranger);
        });

        // Garante que o save nunca foi chamado
        verify(repository, never()).save(any(Task.class));
    }

    // --- TESTES DE DELEÇÃO (DELETE) ---

    @Test
    @DisplayName("Deve deletar Task com sucesso quando o usuário for o dono")
    void shouldDeleteTaskSuccessfullyWhenUserIsOwner() {
        // ARRANGE
        when(repository.findById(20L)).thenReturn(Optional.of(task));

        // ACT
        service.delete(20L, userOwner);

        // ASSERT
        // Verifica se o método deleteById do repositório foi chamado 1 vez
        verify(repository, times(1)).deleteById(20L);
    }

    @Test
    @DisplayName("Deve lançar AccessForbiddenException ao tentar deletar Task de outro usuário")
    void shouldThrowExceptionWhenUserTriesToDeleteOthersTask() {
        // ARRANGE
        when(repository.findById(20L)).thenReturn(Optional.of(task));

        // ACT & ASSERT
        assertThrows(AccessForbiddenException.class, () -> {
            service.delete(20L, userStranger);
        });

        // Garante que a deleção nunca ocorreu
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException ao deletar Task inexistente")
    void shouldThrowExceptionWhenTryingToDeleteNonExistingTask() {
        // ARRANGE
        when(repository.findById(anyLong())).thenReturn(Optional.empty());

        // ACT & ASSERT
        assertThrows(ResourceNotFoundException.class, () -> {
            service.delete(20L, userOwner);
        });

        // Garante que a deleção nunca ocorreu
        verify(repository, never()).deleteById(anyLong());
    }
}