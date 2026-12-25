package com.elleined.atmmachineapi.controller;

import com.elleined.atmmachineapi.dto.APIResponse;
import com.elleined.atmmachineapi.exception.ATMException;
import com.elleined.atmmachineapi.exception.resource.DuplicateResourceException;
import com.elleined.atmmachineapi.exception.resource.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.List;
import java.util.Objects;

@ControllerAdvice
public class ExceptionController {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<APIResponse> handleResourceNotFoundException(ResourceNotFoundException ex) {
        var response = new APIResponse(HttpStatus.NOT_FOUND, Objects.requireNonNullElse(ex.getMessage(), "Resource not found"));
        return new ResponseEntity<>(response, HttpStatus.NOT_FOUND);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<APIResponse> handleDuplicateResourceException(DuplicateResourceException ex) {
        var response = new APIResponse(HttpStatus.CONFLICT, Objects.requireNonNullElse(ex.getMessage(), "Resource already exists"));
        return new ResponseEntity<>(response, HttpStatus.CONFLICT);
    }

    @ExceptionHandler(ATMException.class)
    public ResponseEntity<APIResponse> handleIllegalArgumentException(RuntimeException ex) {
        var response = new APIResponse(HttpStatus.BAD_REQUEST, Objects.requireNonNullElse(ex.getMessage(), "Bad request"));
        return new ResponseEntity<>(response, HttpStatus.BAD_REQUEST);
    }

    @ExceptionHandler(BindException.class)
    public ResponseEntity<List<APIResponse>> handleBindException(BindException ex) {
        List<APIResponse> errors = ex.getBindingResult().getAllErrors().stream()
                .map(ObjectError::getDefaultMessage)
                .map(errorMessage -> new APIResponse(HttpStatus.BAD_REQUEST, errorMessage))
                .toList();
        return new ResponseEntity<>(errors, HttpStatus.BAD_REQUEST);
    }
}
