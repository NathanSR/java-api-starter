package com.api_docker_crud.controller;

import com.api_docker_crud.dto.*;
import com.api_docker_crud.infra.security.TokenService;
import com.api_docker_crud.model.User;
import com.api_docker_crud.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
public class AuthController {

    @Autowired
    private AuthenticationManager authenticationManager;

    @Autowired
    private TokenService tokenService; // O que emite o crachá (Token)

    @Autowired
    private UserService userService;

    @PostMapping("/register")
    public ResponseEntity<LoginResponseDTO> register(@RequestBody @Valid UserRequestDTO data) {

        // 1. Cria o usuário no banco (com senha criptografada)
        userService.save(data);

        // 2. Autentica o usuário recém-criado para gerar o Token imediatamente
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.password());
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // 3. Gera e retorna o Token JWT
        var token = tokenService.generateToken((User) auth.getPrincipal());

        // Retorna 201 Created (ou 200 OK, dependendo da sua preferência) com o token
        return ResponseEntity.status(HttpStatus.CREATED).body(new LoginResponseDTO(token));
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponseDTO> login(@RequestBody @Valid LoginRequestDTO data) {

        // 1. Encapsula login e senha num objeto que o Spring entende
        var usernamePassword = new UsernamePasswordAuthenticationToken(data.email(), data.password());

        // 2. Manda o Spring verificar (Aqui ele chama o AuthorizationService e o PasswordEncoder sozinhos)
        var auth = this.authenticationManager.authenticate(usernamePassword);

        // 3. Se chegou aqui, deu certo! Pegamos o usuário logado.
        var user = (User) auth.getPrincipal();

        // 4. Geramos o token
        var token = tokenService.generateToken(user);

        // 5. Devolvemos
        return ResponseEntity.status(HttpStatus.CREATED).body(new LoginResponseDTO(token));

    }

    @GetMapping("/me")
    public ResponseEntity<UserResponseDTO> getLoggedUser(@AuthenticationPrincipal User user) {

        // TRATAMENTO OBRIGATÓRIO: Se o token for válido, mas o usuário não for carregado
        // por algum motivo (ex: usuário deletado), 'user' pode ser null.
        if (user == null) {
            // Retorna 404 Not Found (ou 401 Unauthorized, dependendo da sua preferência)
            // O 401 é melhor se for por falha de autenticação.
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Agora é seguro usar o objeto 'user'
        // Transformamos a Entity User em um DTO para não expor a senha
        return ResponseEntity.ok(new UserResponseDTO(user));
    }




    @PutMapping("/me")
    public ResponseEntity<UserResponseDTO> updateLoggedUser(
            @RequestBody @Valid UserUpdateDTO data, // DTO para atualização (sem o ID!)
            @AuthenticationPrincipal User loggedUser // Usuário logado
    ) {
        if (loggedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        UserResponseDTO updatedUser = userService.update(loggedUser, data);

        return ResponseEntity.ok(updatedUser);
    }


    @DeleteMapping("/me")
    public ResponseEntity<Void> deleteLoggedUser(@AuthenticationPrincipal User loggedUser) {
        if (loggedUser == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).build();
        }

        // Passa a instância do usuário para o Service
        userService.delete(loggedUser);

        return ResponseEntity.noContent().build();
    }


}
