package com.api_docker_crud.infra.security;

import com.api_docker_crud.dto.ErrorMessageDTO;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import tools.jackson.databind.ObjectMapper;

@Configuration
public class SecurityConfigurations {

    @Autowired
    SecurityFilter securityFilter;

    @Autowired
    private ObjectMapper objectMapper;


    @Bean // @Bean exporta a classe para o Spring conseguir injetar em outros lugares
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(); // O algoritmo de hash mais seguro
    }

    // 2. O Bean que resolve o erro do seu AuthController
    // Ele extrai o AuthenticationManager da configuração padrão do Spring
    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration authenticationConfiguration) throws Exception {
        return authenticationConfiguration.getAuthenticationManager();
    }

    // Adicione este Bean para tratar falhas de autenticação (Token inválido/ausente)
    @Bean
    public AuthenticationEntryPoint authenticationEntryPoint() {
        return (request, response, authException) -> {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED); // 401

            ErrorMessageDTO error = new ErrorMessageDTO(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Acesso Negado",
                    "O token de autenticação está ausente ou inválido."
            );

            // Converte o objeto Java para string JSON
            response.getWriter().write(objectMapper.writeValueAsString(error));
        };
    }

    @Bean
    public AccessDeniedHandler accessDeniedHandler() {
        return (request, response, accessDeniedException) -> {
            response.setContentType("application/json");
            response.setStatus(HttpServletResponse.SC_FORBIDDEN); // 403

            ErrorMessageDTO error = new ErrorMessageDTO(
                    HttpServletResponse.SC_FORBIDDEN,
                    "Acesso Proibido",
                    "Você não tem permissão para acessar este recurso."
            );

            // Converte o objeto Java para string JSON
            response.getWriter().write(objectMapper.writeValueAsString(error));
        };
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                // 1. Desabilita o CSRF (necessário para APIs Stateless)
                .csrf(csrf -> csrf.disable())

                // 2. Configura a sessão como STATELESS (sem cookies de sessão no servidor)
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                // 3. Regras de autorização das rotas
                .authorizeHttpRequests(authorize -> authorize
                        .requestMatchers(HttpMethod.POST, "/auth/login").permitAll()
                        .requestMatchers(HttpMethod.POST, "/auth/register").permitAll()
                        .requestMatchers(HttpMethod.GET, "/users").denyAll()
                        .requestMatchers(HttpMethod.POST, "/users").denyAll()
                        .anyRequest().authenticated()
                )
                .exceptionHandling(handling -> handling
                        .authenticationEntryPoint(authenticationEntryPoint())
                        .accessDeniedHandler(accessDeniedHandler())
                )
                .addFilterBefore(securityFilter, org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter.class)
                .build();
    }


}
