/**
 * BSD 3-Clause License
 * Copyright (c) 2024, Anonymous Peer Review
 */

package com.oltpbenchmark.benchmarks.tpcc.controller;

import jakarta.validation.ConstraintViolationException;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

/**
 * Methods in a @RestControllerAdvice apply globally to all controller.
 * Especially, this controller declare @ExceptionHandler to be shared across multiple controllers.
 */
@RestControllerAdvice
public class ExceptionHandlerRestControllerAdvice {

    /**
     * This method generates the server response when controllers inputs for an incoming request
     * are missing or have not been validated.
     *
     * @return The server response.
     * @see org.springframework.web.bind.annotation.ModelAttribute as controller method parameter
     * @see org.springframework.web.bind.annotation.RequestBody as controller method parameter
     * @see org.springframework.web.bind.annotation.PathVariable as controller method parameter
     * @see org.springframework.web.bind.annotation.RequestParam as controller method parameter
     */
    @ExceptionHandler({
        ConstraintViolationException.class,
        MethodArgumentNotValidException.class,
        MethodArgumentTypeMismatchException.class,
        MissingServletRequestParameterException.class
    })
    public ResponseEntity<Void> handleControllerInputValidationException() {
        return ResponseEntity.badRequest().build();
    }

    /**
     * This method generates the server response for any exception not handled by other exception handlers.
     * @return The server response.
     */
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Void> handleControllerException() {
        return ResponseEntity.internalServerError().build();
    }
}
