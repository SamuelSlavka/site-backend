package com.backend.api.core.error;

import com.backend.api.core.error.entity.ErrorMessage;
import com.backend.api.security.error.ForbiddenException;
import com.backend.api.security.error.UnauthorizedException;
import com.backend.api.wiki.domain.exception.NotAllowedException;
import com.backend.api.wiki.domain.exception.NotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.lang.NonNull;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.ArrayList;
import java.util.List;

@ControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {
    private final Logger logger = LoggerFactory.getLogger((GlobalExceptionHandler.class));

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<ErrorMessage> notFoundException(NotFoundException exception) {
        logger.warn("Not found: {}", exception.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.NOT_FOUND.value(), "Not Found", exception.getMessage(), "NOT_FOUND");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(com.backend.api.smart.domain.exception.NotFoundException.class)
    public ResponseEntity<ErrorMessage> smartNotFoundException(com.backend.api.smart.domain.exception.NotFoundException exception) {
        logger.warn("Not found: {}", exception.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.NOT_FOUND.value(), "Not Found", exception.getMessage(), "NOT_FOUND");
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
    }

    @ExceptionHandler(ForbiddenException.class)
    public ResponseEntity<ErrorMessage> forbiddenException(ForbiddenException exception) {
        logger.warn("Forbidden: {}", exception.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.FORBIDDEN.value(), "Forbidden", exception.getMessage(), "FORBIDDEN");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(error);
    }

    @ExceptionHandler(NotAllowedException.class)
    public ResponseEntity<ErrorMessage> notAllowedException(NotAllowedException exception) {
        logger.warn("Not allowed: {}", exception.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.METHOD_NOT_ALLOWED.value(), "Method Not Allowed", exception.getMessage(), "NOT_ALLOWED");
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED).body(error);
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ErrorMessage> unauthorizedException(Exception exception) {
        logger.warn("Unauthorized: {}", exception.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.UNAUTHORIZED.value(), "Unauthorized", exception.getMessage(), "UNAUTHORIZED");
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(error);
    }

    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            @NonNull MethodArgumentNotValidException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request) {
        logger.warn("Validation failed: {}", ex.getMessage());
        ErrorMessage error = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), "Bad Request", "Validation failed");
        error.setErrorCode("VALIDATION_ERROR");
        
        List<ErrorMessage.FieldError> fieldErrors = new ArrayList<>();
        ex.getBindingResult().getFieldErrors().forEach(fe ->
            fieldErrors.add(new ErrorMessage.FieldError(fe.getField(), fe.getRejectedValue(), fe.getDefaultMessage()))
        );
        error.setErrors(fieldErrors);
        
        return handleExceptionInternal(ex, error, headers, status, request);
    }

    @Override
    protected ResponseEntity<Object> handleHttpMessageNotReadable(
            @NonNull HttpMessageNotReadableException ex,
            @NonNull HttpHeaders headers,
            @NonNull HttpStatusCode status,
            @NonNull WebRequest request) {
        logger.warn("Unreadable HTTP message: {}", ex.getMessage(), ex);
        ErrorMessage error = new ErrorMessage(HttpStatus.BAD_REQUEST.value(), "Bad Request", "Message not readable");
        error.setErrorCode("BAD_REQUEST");
        return handleExceptionInternal(ex, error, headers, status, request);
    }
}
