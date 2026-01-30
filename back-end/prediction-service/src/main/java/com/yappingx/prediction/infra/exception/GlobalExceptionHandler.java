package com.yappingx.prediction.infra.exception;

import com.yappingx.prediction.domain.exception.*;
import jakarta.persistence.EntityNotFoundException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(EntityNotFoundException.class)
    public ResponseEntity<?> handle404() {
        log.warn("Entity not found");
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<?> handle400(MethodArgumentNotValidException ex) {
        log.debug("Validation error occurred: {}", ex.getMessage());
        var erros = ex.getFieldErrors();
        return ResponseEntity.badRequest().body(erros.stream()
                .map(ValidationErrorResponse::new).toList());
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<?> handle400(HttpMessageNotReadableException ex) {
        log.warn("Malformed JSON request: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ExceptionMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(ValidationException.class)
    public ResponseEntity<?> handleBusinessRuleError(ValidationException ex) {
        log.warn("Business rule validation failed: {}", ex.getMessage());
        return ResponseEntity.badRequest().body(new ExceptionMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(AuthorizationException.class)
    public ResponseEntity<?> handleAuthorizationException(AuthorizationException ex) {
        log.warn("Authorization failed: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ExceptionMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<?> handleBadCredentials() {
        log.warn("Bad credentials provided during authentication");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ExceptionMessageResponse("Credenciais inválidas"));
    }

    @ExceptionHandler(AuthenticationException.class)
    public ResponseEntity<?> handleAuthentication() {
        log.warn("Authentication failed");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(new ExceptionMessageResponse("Falha na autenticação"));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<?> handleAccessDenied() {
        log.warn("Access denied to resource");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ExceptionMessageResponse("Acesso negado"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<?> handle500(Exception ex) {
        log.error("Unexpected error occurred", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(new ExceptionMessageResponse(ex.getLocalizedMessage()));
    }

    @ExceptionHandler(DataScienceApiOfflineException.class)
    public ResponseEntity<ExceptionMessageResponse> handleDataScienceApiOffline(DataScienceApiOfflineException ex) {
        log.error("Data Science API is offline: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(new ExceptionMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(AirportNotFoundException.class)
    public ResponseEntity<ExceptionMessageResponse> handleAirportNotFound(AirportNotFoundException ex) {
        log.warn("Airport not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ExceptionMessageResponse(ex.getMessage()));
    }

    @ExceptionHandler(AirlineNotFoundException.class)
    public ResponseEntity<ExceptionMessageResponse> handleAirlineNotFound(AirlineNotFoundException ex) {
        log.warn("Airline not found: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ExceptionMessageResponse(ex.getMessage()));
    }

    private record ValidationErrorResponse(String campo, String mensagem) {
        public ValidationErrorResponse(FieldError erro) {
            this(erro.getField(), erro.getDefaultMessage());
        }
    }

    private record ExceptionMessageResponse(
            String type,
            String msg
    ){
        public ExceptionMessageResponse(String m){
            this("Exception", m);
        }
    }
}
