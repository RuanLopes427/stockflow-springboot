package com.ruanlopes.stockflow.common.web;

import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> resourceNotFoundHandler(ResourceNotFoundException e, HttpServletRequest request){

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problemDetail.setDetail(e.getMessage());
        problemDetail.setTitle("Resource not found");
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("code", StatusErrors.RESOURCE_NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ProblemDetail> duplicateResourceHandler(DuplicateResourceException e, HttpServletRequest request){

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problemDetail.setDetail(e.getMessage());
        problemDetail.setTitle("Conflict error");
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("code", StatusErrors.DUPLICATE_RESOURCE);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> methodArgumentNotValidHandler(MethodArgumentNotValidException e, HttpServletRequest request){

        ProblemDetail problemDetail = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setStatus(HttpStatus.BAD_REQUEST);
        problemDetail.setTitle("Invalid data");
        problemDetail.setDetail("One or more fields are invalids");
        problemDetail.setInstance(URI.create(request.getRequestURI()));

        List<Errors>  list = e.getBindingResult().
                getFieldErrors().
                stream().
                map(o  -> new Errors(o.getField(), o.getDefaultMessage())).
                toList();

        problemDetail.setProperty("errors", list);
        problemDetail.setProperty("code", StatusErrors.VALIDATION_ERROR);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

}
