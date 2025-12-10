package com.api_docker_crud.model;

import jakarta.persistence.*; // Importa as anotações JPA
import lombok.Data; // Cria Getters/Setters/ToString sozinho
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.GrantedAuthority;
import java.util.Collection;
import java.util.List;

@Data // O Lombok gera o código repetitivo aqui
@Entity // Diz ao Spring: "Isso é uma tabela no banco"
@Table(name = "tb_users") // Nome da tabela no MySQL
public class User implements UserDetails {

    @Id // Chave primária
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto-increment (1, 2, 3...)
    private Long id;

    @Column(nullable = false) // Não aceita nulo
    private String name;

    @Column(unique = true, nullable = false) // Email único
    private String email;

    private String password; // Simplificado (sem criptografia por enquanto)

    // O Spring precisa saber qual campo é o login
    @Override
    public String getUsername() {
        return email; // Usaremos o email como login
    }

    // O Spring precisa saber qual campo é a senha
    @Override
    public String getPassword() {
        return password;
    }

    // Controle de permissões (Perfil). Por enquanto retorne lista vazia.
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(); // ou List.of(new SimpleGrantedAuthority("ROLE_USER"));
    }

    // Boilerplate obrigatório (retorne true para tudo por enquanto)
    @Override public boolean isAccountNonExpired() { return true; }
    @Override public boolean isAccountNonLocked() { return true; }
    @Override public boolean isCredentialsNonExpired() { return true; }
    @Override public boolean isEnabled() { return true; }

}