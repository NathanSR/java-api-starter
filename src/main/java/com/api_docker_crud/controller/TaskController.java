package com.api_docker_crud.controller;

import com.api_docker_crud.dto.*;
import com.api_docker_crud.model.User;
import com.api_docker_crud.service.CsvExportService;
import com.api_docker_crud.service.TaskService;
import jakarta.annotation.Resource;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.InputStreamResource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController // Diz que essa classe recebe requisições HTTP
@RequestMapping("/tasks") // Prefixo da rota: http://localhost:8080/tasks
public class TaskController {

    @Autowired
    private TaskService service;

    @Autowired
    private CsvExportService csvExportService;

    @GetMapping // GET /tasks
    public Page<TaskResponseDTO> getAll(
            @PageableDefault(size = 10, sort = {"description"}) Pageable pageable,
            @AuthenticationPrincipal User owner
    ) {
        return service.findAll(pageable, owner);
    }

    @PostMapping // POST /tasks
    public ResponseEntity<TaskResponseDTO> create(
            @RequestBody @Valid TaskRequestDTO data,
            @AuthenticationPrincipal User owner
    ) {
        TaskResponseDTO responseDTO = service.save(data, owner);
        return ResponseEntity.ok(responseDTO);
    }

    @GetMapping("/{id}") // GET /tasks/1
    public ResponseEntity<TaskResponseDTO> getById(
            @PathVariable Long id,
            @AuthenticationPrincipal User owner
    ) {
        if (owner == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        TaskResponseDTO task = service.findById(id, owner);

        return ResponseEntity.ok(task);
    }

    @DeleteMapping("/{id}") // DELETE /tasks/1
    public void delete(
            @PathVariable Long id,
            @AuthenticationPrincipal User owner
    ) {
        service.delete(id, owner);
    }

    @PutMapping("/{id}")
    public ResponseEntity<TaskResponseDTO> update(
            @PathVariable Long id,
            @RequestBody TaskUpdateDTO taskDetails,
            @AuthenticationPrincipal User owner
    ) {
        if (owner == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        TaskResponseDTO updatedTask = service.update(id, taskDetails, owner);

        return ResponseEntity.ok(updatedTask);
    }


    @GetMapping("/export")
    public ResponseEntity<InputStreamResource> exportTasksCsv(@AuthenticationPrincipal User owner) {

        List<TaskResponseDTO> tasks = service.findAll(Pageable.unpaged(), owner).getContent();

        // 1. Define Cabeçalhos específicos da Task
        String[] headers = { "ID", "Descrição", "Concluída", "ID do Dono" };

        // 2. Formata os dados no formato String[]
        List<String[]> data = tasks.stream()
                .map(task -> new String[]{
                        String.valueOf(task.id()),
                        task.description(),
                        task.completed() ? "Sim" : "Não",
                        String.valueOf(owner.getId()) // Use o ID do dono logado se o DTO não tiver
                })
                .toList();

        // 3. Usa o serviço genérico
        InputStreamResource file = new InputStreamResource(csvExportService.exportToCsv(headers, data));

        // 4. Retorna a resposta HTTP
        String filename = "minhas_tarefas.csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/csv"))
                .body(file);
    }
}