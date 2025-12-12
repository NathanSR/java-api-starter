package com.api_docker_crud.infra.security;

import com.api_docker_crud.model.User;
import com.api_docker_crud.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthorizationServiceTest {

    @Mock
    private UserRepository userRepository;

    // Injeta os mocks na classe que implementa UserDetailsService
    @InjectMocks
    private AuthorizationService authorizationService;

    private User user;
    private final String TEST_EMAIL = "test@example.com";
    private final String ENCODED_PASSWORD = "$2a$10$encodedhash";

    @BeforeEach
    void setup() {
        user = new User();
        user.setId(1L);
        user.setEmail(TEST_EMAIL);
        user.setPassword(ENCODED_PASSWORD);
    }

//    @Test
//    @DisplayName("Deve carregar UserDetails com sucesso para um email existente")
//    void shouldLoadUserByUsernameSuccessfully() {
//        // ARRANGE: Mocka a busca do repositório para retornar o usuário
//        when(userRepository.findByEmail(TEST_EMAIL)).thenReturn(Optional.of(user));
//
//        // ACT: Chama o método de carregamento do Spring Security
//        UserDetails foundUserDetails = authorizationService.loadUserByUsername(TEST_EMAIL);
//
//        // ASSERT: Verifica se o UserDetails retornado é o usuário esperado
//        assertNotNull(foundUserDetails);
//        assertEquals(TEST_EMAIL, foundUserDetails.getUsername());
//        verify(userRepository, times(1)).findByEmail(TEST_EMAIL);
//    }
//
//    @Test
//    @DisplayName("Deve lançar UsernameNotFoundException para um email inexistente")
//    void shouldThrowExceptionWhenUserNotFound() {
//        // ARRANGE: Mocka a busca para retornar Optional vazio
//        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
//
//        // ACT & ASSERT: Verifica se a exceção correta é lançada
//        assertThrows(UsernameNotFoundException.class, () -> {
//            authorizationService.loadUserByUsername("nonexistent@email.com");
//        });
//
//        verify(userRepository, times(1)).findByEmail(anyString());
//    }
}