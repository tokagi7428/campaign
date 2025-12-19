package com.discount.campaign.validate;

import jakarta.validation.UnexpectedTypeException;
import jakarta.validation.ValidationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.util.ObjectUtils;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ValidationException.class)
    public Map<String, Object> handleValidate(ValidationException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("errors", ex.getMessage());
        response.put("message", "Validate request error");

        return response;
    }

    @ExceptionHandler(UnexpectedTypeException.class)
    public Map<String, Object> handleUnexpectedType(UnexpectedTypeException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bad request");
        response.put("errors", ex.getMessage());
        return response;
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public Map<String, String> handleValidationErrors(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();

        ex.getBindingResult().getFieldErrors()
                .forEach(error -> errors.put(
                        error.getField(),
                        error.getDefaultMessage()
                ));

        return errors;
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public Map<String, Object> handleValidationErrors(HttpMessageNotReadableException ex) {
        Throwable cause = !ObjectUtils.isEmpty(ex.getCause().getCause()) ? ex.getCause().getCause() : ex.getCause();

        if (cause instanceof IllegalArgumentException) {
            Map<String, Object> response = new HashMap<>();
            response.put("message", "Bad request");
            response.put("errors", cause.getMessage());
            return response;
        }

        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bad request");
        response.put("errors", "Invalid request format");
        return response;
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public Map<String, Object> handleValidation(IllegalArgumentException ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("message", "Bad request");
        response.put("errors", ex.getMessage());
        return response;
    }

    @ExceptionHandler(Exception.class)
    @ResponseStatus(HttpStatus.INTERNAL_SERVER_ERROR)
    public Map<String, Object> handleUnexpected(Exception ex) {
        Map<String, Object> response = new HashMap<>();
        response.put("error", HttpStatus.INTERNAL_SERVER_ERROR.value());
        response.put("message", ex.getMessage());
        return response;
    }

}
