package com.elleined.atmmachineapi.controller;

import com.elleined.atmmachineapi.exception.ATMException;
import com.elleined.atmmachineapi.exception.resource.DuplicateResourceException;
import com.elleined.atmmachineapi.exception.resource.ResourceNotFoundException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.validation.BindException;
import org.springframework.validation.ObjectError;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Objects;
import java.util.stream.Collectors;

@RestControllerAdvice
public class ExceptionController {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleResourceNotFoundException(ResourceNotFoundException ex) {
        String detail = Objects.requireNonNullElse(ex.getMessage(), "Resource not found");
        return ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, detail);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ProblemDetail handleDuplicateResourceException(DuplicateResourceException ex) {
        String detail = Objects.requireNonNullElse(ex.getMessage(), "Resource already exists");
        return ProblemDetail.forStatusAndDetail(HttpStatus.CONFLICT, detail);
    }

    @ExceptionHandler({ATMException.class, BindException.class})
    public ProblemDetail handleBadRequest(Exception ex) {
        String detail = ex instanceof BindException bindException
                ? bindException.getBindingResult().getAllErrors().stream()
                        .map(ObjectError::getDefaultMessage)
                        .filter(Objects::nonNull)
                        .collect(Collectors.joining("; "))
                : Objects.requireNonNullElse(ex.getMessage(), "Bad request");
        if (detail.isBlank()) {
            detail = "Bad request";
        }
        return ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST, detail);
    }
}
