package com.api_docker_crud.controller;

import com.api_docker_crud.dto.UserResponseDTO;
import com.api_docker_crud.dto.UserUpdateDTO;
import com.api_docker_crud.dto.UserRequestDTO;
import com.api_docker_crud.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;

@RestController // Diz que essa classe recebe requisições HTTP
@RequestMapping("/users") // Prefixo da rota: http://localhost:8080/users
public class UserController {

    @Autowired
    private UserService service;



    @PostMapping // POST /users
    public ResponseEntity<UserResponseDTO> create(@RequestBody UserRequestDTO user) {
        UserResponseDTO responseDTO = service.save(user);
        return ResponseEntity.ok(responseDTO);
    }



    @GetMapping // GET /users
    public Page<UserResponseDTO> getAll(@PageableDefault(size = 10, sort = {"name"}) Pageable pageable) {
        return service.findAll(pageable);
    }



    @GetMapping("/{id}") // GET /users/1
    public ResponseEntity<UserResponseDTO> getById(@PathVariable Long id) {
        return service.findById(id)
                .map(UserResponseDTO::new) // Transforma User em UserResponseDTO
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }



//    @PatchMapping("/{id}") // PUT /users/1
//    public ResponseEntity<UserResponseDTO> update(@PathVariable Long id, @RequestBody @Valid UserUpdateDTO userDetails) {
//
//        return service.update(id, userDetails)
//                .map(UserResponseDTO::new) // Transforma o User atualizado em DTO
//                .map(ResponseEntity::ok)
//                .orElseGet(() -> ResponseEntity.notFound().build());
//    }



//    @DeleteMapping("/{id}") // DELETE /users/1
//    public void delete(@PathVariable Long id) {
//        service.delete(id);
//    }


}