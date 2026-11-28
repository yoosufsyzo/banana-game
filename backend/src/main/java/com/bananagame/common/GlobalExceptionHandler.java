/*
 * Banana Game – GlobalExceptionHandler.java
 * ERROR HANDLING: whatever goes wrong, the frontend always gets the same simple JSON shape:
 *     { "message": "..." }
 * backend.js shows that message to the player. Unexpected errors are logged on the server,
 * but the player only sees a general message (we never send stack traces to the browser).
 *
 * CIS046-3 Software for Enterprise
 * Code written with help from Claude (AI assistant, Anthropic) and reviewed by the student.
 */
package com.bananagame.common;

import java.util.Map;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.resource.NoResourceFoundException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    // Our own errors, e.g. "That username is already taken."
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Map<String, String>> handleApi(ApiException ex) {
        return reply(ex.getStatus(), ex.getMessage());
    }

    // A field failed a check like @NotBlank or @Email: send the first problem
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().isEmpty()
                ? "Invalid request."
                : ex.getBindingResult().getFieldErrors().get(0).getDefaultMessage();
        return reply(HttpStatus.BAD_REQUEST, message);
    }

    // Broken JSON, or a value like difficulty "SUPERHARD" that doesn't exist
    @ExceptionHandler({HttpMessageNotReadableException.class,
                       MethodArgumentTypeMismatchException.class,
                       MissingServletRequestParameterException.class})
    public ResponseEntity<Map<String, String>> handleBadRequest(Exception ex) {
        return reply(HttpStatus.BAD_REQUEST, "Invalid request.");
    }

    // Two people registering the same username at the exact same moment
    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Map<String, String>> handleDuplicate(DataIntegrityViolationException ex) {
        return reply(HttpStatus.CONFLICT, "That username or email is already in use.");
    }

    // An address that doesn't exist, e.g. /api/nothing
    @ExceptionHandler(NoResourceFoundException.class)
    public ResponseEntity<Map<String, String>> handleNotFound(NoResourceFoundException ex) {
        return reply(HttpStatus.NOT_FOUND, "Not found.");
    }

    // e.g. a GET request to an address that only accepts POST
    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<Map<String, String>> handleWrongMethod(HttpRequestMethodNotSupportedException ex) {
        return reply(HttpStatus.METHOD_NOT_ALLOWED, "This request method is not allowed here.");
    }

    // Anything else: log the details for us, show a general message to the player
    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleUnexpected(Exception ex) {
        log.error("Unexpected error", ex);
        return reply(HttpStatus.INTERNAL_SERVER_ERROR, "Something went wrong on the server.");
    }

    private ResponseEntity<Map<String, String>> reply(HttpStatus status, String message) {
        return ResponseEntity.status(status).body(Map.of("message", message));
    }
}
