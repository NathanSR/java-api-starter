package com.api_docker_crud.service;

import com.api_docker_crud.dto.UserResponseDTO;
import com.api_docker_crud.model.User;
import com.api_docker_crud.dto.UserUpdateDTO;
import com.api_docker_crud.dto.UserRequestDTO;
import com.api_docker_crud.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    @Autowired // Injeção de Dependência: O Spring traz o repository pronto pra cá
    private UserRepository repository;

    @Autowired
    private PasswordEncoder passwordEncoder;


    // Verificar se usuario existe
    public User checkExistingUser(Long id) {
        return repository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Usuário com ID " + id + " não encontrado."));
    }


    // Listar todos
    public Page<UserResponseDTO> findAll(Pageable pageable) {
        // 1. Chama o findAll do Repository, que aceita o Pageable
        // O Repository faz a query SELECT * com LIMIT/OFFSET E o COUNT(*) automático.
        Page<User> userPage = repository.findAll(pageable);

        // 2. Mapeia a Page<Entity> para Page<DTO>
        // O método .map() da interface Page faz o mapeamento de cada item na lista
        // para o DTO, mantendo todos os metadados da página (total de elementos, etc.).
        return userPage.map(UserResponseDTO::new);
    }


    // Criar novo (com uma validação simples)
    public UserResponseDTO save(UserRequestDTO user) {
        User newUser = new User();
        newUser.setName(user.name());
        newUser.setEmail(user.email());

        // AQUI ESTÁ O SEGREDO: Nunca salve a senha pura
        String cryptedPass = passwordEncoder.encode(user.password());
        newUser.setPassword(cryptedPass);

        // 2. Salva a Entity no banco
        User savedUser = repository.save(newUser);

        // 3. Retorna o DTO de Resposta
        return new UserResponseDTO(savedUser);
    }


    // Buscar por ID
    public Optional<User> findById(Long id) {
        return repository.findById(id);
    }


    // Atualizar por ID
    public UserResponseDTO update(User loggedUser, UserUpdateDTO data) {

        if (data.name() != null && !data.name().isBlank()) {
            loggedUser.setName(data.name());
        }

        if (data.email() != null  && !data.email().isBlank()) {
            loggedUser.setEmail(data.email());
        }

        User updatedUser = repository.save(loggedUser);

        return new UserResponseDTO(updatedUser);
    }


    // Deletar
    public void delete(User loggedUser) {
        repository.deleteById(loggedUser.getId());
    }

}