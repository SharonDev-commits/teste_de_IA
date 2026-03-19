package com.itau.desafio.exception;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

/**
 * Tratamento global de erros para a API.
 *
 * Intercepta exceções comuns e retorna os status HTTP corretos
 * conforme especificado no desafio.
 */
@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /**
     * JSON inválido ou tipo de dado errado → 400 Bad Request
     */
    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<Void> handleJsonInvalido(HttpMessageNotReadableException ex) {
        log.warn("Requisição com JSON inválido: {}", ex.getMessage());
        return ResponseEntity.badRequest().build();
    }

    /**
     * Campos obrigatórios ausentes ou violação de @Valid → 422 Unprocessable Entity
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Void> handleValidacaoBean(MethodArgumentNotValidException ex) {
        log.warn("Erro de validação: {}", ex.getMessage());
        return ResponseEntity.unprocessableEntity().build();
    }

    /**
     * Outros erros genéricos inesperados → 500 Internal Server Error
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Void> handleGenerico(Exception ex) {
        log.error("Erro inesperado: {}", ex.getMessage(), ex);
        return ResponseEntity.internalServerError().build();
    }
}
