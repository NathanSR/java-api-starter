package com.api_docker_crud.service;

import com.api_docker_crud.dto.PostRequestDTO;
import com.api_docker_crud.dto.PostResponseDTO;
import com.api_docker_crud.infra.exception.AccessForbiddenException;
import com.api_docker_crud.infra.exception.ResourceNotFoundException;
import com.api_docker_crud.model.Post;
import com.api_docker_crud.model.User;
import com.api_docker_crud.repository.PostRepository;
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

// 1. @ExtendWith: Diz ao JUnit para usar o Mockito para gerenciar os Mocks
@ExtendWith(MockitoExtension.class)
class PostServiceTest {

    // 2. @Mock: Cria uma versão "falsa" do repositório. Não conecta no banco real!
    @Mock
    private PostRepository repository;

    // 3. @InjectMocks: Cria uma instância real do Service e injeta o Mock acima nele.
    @InjectMocks
    private PostService service;

    private User userAuthor;
    private User userHacker;
    private Post post;
    private PostRequestDTO postDTO;

    // Roda antes de CADA teste para limpar as variáveis
    @BeforeEach
    void setup() {
        // Preparando dados fictícios
        userAuthor = new User();
        userAuthor.setId(1L);
        userAuthor.setEmail("author@test.com");

        userHacker = new User();
        userHacker.setId(99L); // ID diferente

        post = new Post();
        post.setId(10L);
        post.setTitle("Post Original");
        post.setContent("Conteudo Original");
        post.setAuthor(userAuthor); // O post é do user 1

        postDTO = new PostRequestDTO("Novo Titulo", "Novo Conteudo");
    }

    @Test
    @DisplayName("Deve criar um post com sucesso")
    void shouldCreatePostSuccessfully() {
        // --- ARRANGE (Preparar) ---
        // Dizemos ao Mock: "Quando chamarem o save, retorne o objeto 'post'"
        when(repository.save(any(Post.class))).thenReturn(post);

        // --- ACT (Agir) ---
        PostResponseDTO result = service.save(postDTO, userAuthor);

        // --- ASSERT (Verificar) ---
        assertNotNull(result); // O resultado não pode ser nulo
        assertEquals(post.getTitle(), result.title()); // O título deve ser o esperado
        verify(repository, times(1)).save(any(Post.class)); // Verifica se o repository foi chamado 1 vez
    }

    @Test
    @DisplayName("Deve deletar post com sucesso quando usuário é o dono")
    void shouldDeletePostWhenUserIsOwner() {
        // --- ARRANGE ---
        // Simula que o banco encontrou o post
        when(repository.findById(10L)).thenReturn(Optional.of(post));

        // --- ACT ---
        // Tenta deletar passando o ID e o Autor correto
        service.delete(10L, userAuthor);

        // --- ASSERT ---
        // Verifica se o método deleteById foi chamado no repositório
        verify(repository, times(1)).deleteById(10L);
    }

    @Test
    @DisplayName("Deve lançar AccessForbiddenException ao tentar deletar post de outro usuário")
    void shouldThrowExceptionWhenUserIsNotOwner() {
        // --- ARRANGE ---
        when(repository.findById(10L)).thenReturn(Optional.of(post));

        // --- ACT & ASSERT ---
        // Verifica se ao chamar o método com o 'userHacker', a exceção é lançada
        assertThrows(AccessForbiddenException.class, () -> {
            service.delete(10L, userHacker);
        });

        // Garante que o método deleteById NUNCA foi chamado (segurança funcionou)
        verify(repository, never()).deleteById(anyLong());
    }

    @Test
    @DisplayName("Deve lançar ResourceNotFoundException quando post não existe")
    void shouldThrowExceptionWhenPostNotFound() {
        // --- ARRANGE ---
        // Simula que o banco retornou vazio
        when(repository.findById(10L)).thenReturn(Optional.empty());

        // --- ACT & ASSERT ---
        assertThrows(ResourceNotFoundException.class, () -> {
            service.delete(10L, userAuthor);
        });
    }
}