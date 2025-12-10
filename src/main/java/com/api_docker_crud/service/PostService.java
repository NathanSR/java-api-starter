package com.api_docker_crud.service;

import com.api_docker_crud.dto.PostUpdateDTO;
import com.api_docker_crud.infra.exception.AccessForbiddenException;
import com.api_docker_crud.infra.exception.ResourceNotFoundException;
import com.api_docker_crud.model.Post;
import com.api_docker_crud.dto.PostRequestDTO;
import com.api_docker_crud.dto.PostResponseDTO;
import com.api_docker_crud.model.User;
import com.api_docker_crud.repository.PostRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class PostService {

    @Autowired // Injeção de Dependência: O Spring traz o repository pronto pra cá
    private PostRepository repository;

    @Autowired
    private UserService userService;


    // Listar todos
    public Page<PostResponseDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable)
                .map(PostResponseDTO::new);
    }


    // Criar novo (com uma validação simples)
    public PostResponseDTO save(PostRequestDTO data, User author) {

        Post newPost = new Post();
        newPost.setTitle(data.title());
        newPost.setContent(data.content());
        newPost.setAuthor(author);

        Post savedPost = repository.save(newPost);

        return new PostResponseDTO(savedPost); // Retorna o DTO de Resposta
    }


    // Buscar por ID
    public PostResponseDTO findById(Long id) {

        Post post = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post não encontrado."));

        return new PostResponseDTO(post);
    }


    // Atualizar por ID
    public PostResponseDTO update(Long id, PostUpdateDTO postDetails, User author) {

        // 1. Busca o Post, lançando 404 se não for encontrado
        Post existingPost = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post não encontrado.")); // Lança 404

        // 2. VERIFICAÇÃO DE AUTORIZAÇÃO (Regra de posse)
        if (!existingPost.getAuthor().getId().equals(author.getId())) {
            // Lança 403 Forbidden (usando a exceção customizada que criamos)
            throw new AccessForbiddenException("Você não tem permissão para atualizar este post.");
        }

        // 3. Lógica de update parcial
        if (postDetails.title() != null) {
            existingPost.setTitle(postDetails.title());
        }
        if (postDetails.content() != null) {
            existingPost.setContent(postDetails.content());
        }

        // 4. Salva e retorna o DTO
        Post updatedPost = repository.save(existingPost);
        return new PostResponseDTO(updatedPost);
    }


    // Deletar
    public void delete(Long id, User author) {
        Post postToDelete = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Post não encontrado."));

        // 1. VERIFICAÇÃO DE AUTORIZAÇÃO: O usuário logado é o autor do post?
        if (!postToDelete.getAuthor().getId().equals(author.getId())) {
            // Se não for, lançamos uma exceção de acesso negado
            throw new AccessDeniedException("Você não tem permissão para deletar este post.");
        }

        // 2. Se a verificação passou, deletamos.
        repository.deleteById(id);
    }
}