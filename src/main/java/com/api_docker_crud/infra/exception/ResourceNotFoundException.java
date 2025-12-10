package com.api_docker_crud.infra.exception;

// Esta exceção será lançada quando um ID não for encontrado no banco
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}