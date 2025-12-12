package com.api_docker_crud.controller;

import com.api_docker_crud.dto.PostRequestDTO;
import com.api_docker_crud.dto.PostResponseDTO;
import com.api_docker_crud.dto.PostUpdateDTO;
import com.api_docker_crud.model.User;
import com.api_docker_crud.service.CsvExportService;
import com.api_docker_crud.service.PostService;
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
@RequestMapping("/posts") // Prefixo da rota: http://localhost:8080/posts
public class PostController {

    @Autowired
    private PostService service;

    @Autowired
    private CsvExportService csvExportService;


    @GetMapping // GET /posts?page=0&size=10
    public Page<PostResponseDTO> getAll(
            @PageableDefault(size = 10, sort = {"title"}) Pageable pageable
    ) {
        return service.findAll(pageable);
    }


    @PostMapping // POST /posts
    public ResponseEntity<PostResponseDTO> create(
            @RequestBody @Valid PostRequestDTO data,
            @AuthenticationPrincipal User author
    ) {
        if (author == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        PostResponseDTO responseDTO = service.save(data, author);
        return ResponseEntity.ok(responseDTO);
    }


    @GetMapping("/{id}") // GET /posts/1
    public ResponseEntity<PostResponseDTO> getById(@PathVariable Long id) {

        PostResponseDTO post = service.findById(id);

        return ResponseEntity.ok(post);
    }


    @DeleteMapping("/{id}") // DELETE /posts/1
    public void delete(@PathVariable Long id, @AuthenticationPrincipal User author) {
        service.delete(id, author);
    }


    @PutMapping("/{id}")
    public ResponseEntity<PostResponseDTO> update(
            @PathVariable Long id,
            @RequestBody PostUpdateDTO postDetails,
            @AuthenticationPrincipal User author
    ) {

        if (author == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        PostResponseDTO updatedPost = service.update(id, postDetails, author);

        return ResponseEntity.ok(updatedPost);
    }


    @GetMapping("/export")
    public ResponseEntity<InputStreamResource> exportPostsCsv(@AuthenticationPrincipal User author) {

        // Nota: Crie um método findAllList no PostService que retorna List<PostResponseDTO>
        List<PostResponseDTO> posts = service.findAll(Pageable.unpaged()).getContent();

        // 1. Define Cabeçalhos específicos do Post
        String[] headers = { "ID", "Título", "Conteúdo", "ID do Autor" };

        // 2. Formata os dados no formato String[]
        List<String[]> data = posts.stream()
                .map(post -> new String[]{
                        String.valueOf(post.id()),
                        post.title(),
                        post.content(),
                        String.valueOf(author.getId()) // Adaptar conforme sua estrutura de DTO
                })
                .toList();

        // 3. Usa o serviço genérico
        InputStreamResource file = new InputStreamResource(csvExportService.exportToCsv(headers, data));

        // 4. Retorna a resposta HTTP
        String filename = "meus_posts.csv";
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=" + filename)
                .contentType(MediaType.parseMediaType("application/csv"))
                .body(file);
    }

}