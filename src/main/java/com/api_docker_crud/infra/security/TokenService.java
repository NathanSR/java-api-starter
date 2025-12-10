package com.api_docker_crud.infra.security;

import com.api_docker_crud.model.User;
import com.auth0.jwt.JWT;
import com.auth0.jwt.algorithms.Algorithm;
import com.auth0.jwt.exceptions.JWTCreationException;
import com.auth0.jwt.exceptions.JWTVerificationException;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.time.ZoneOffset;

@Service
public class TokenService {

    // Em produção, isso vem de uma variável de ambiente!
    private String secret = "minha-chave-super-secreta";

    public String generateToken(User user) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.create()
                    .withIssuer("api-docker-crud") // Quem emitiu
                    .withSubject(user.getEmail())  // Quem é o dono do token
                    .withExpiresAt(LocalDateTime.now().plusHours(2).toInstant(ZoneOffset.of("-03:00"))) // Expira em 2h
                    .sign(algorithm); // Assina

        } catch (JWTCreationException exception) {
            throw new RuntimeException("Erro ao gerar token", exception);
        }
    }

    public String validateToken(String token) {
        try {
            Algorithm algorithm = Algorithm.HMAC256(secret);
            return JWT.require(algorithm)
                    .withIssuer("api-docker-crud")
                    .build()
                    .verify(token)
                    .getSubject(); // Retorna o email do usuário
        } catch (JWTVerificationException exception) {
            return ""; // Token inválido
        }
    }
}