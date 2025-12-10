package com.api_docker_crud.infra.exception;

// Esta exceção será lançada quando a regra de negócio for violada (ex: tentar deletar post de outro)
public class AccessForbiddenException extends RuntimeException {
    public AccessForbiddenException(String message) {
        super(message);
    }
}