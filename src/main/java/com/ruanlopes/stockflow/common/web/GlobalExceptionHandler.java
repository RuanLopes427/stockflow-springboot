package com.ruanlopes.stockflow.common.web;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import jakarta.persistence.Enumerated;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.lang.annotation.Repeatable;
import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ProblemDetail> resourceNotFoundHandler(ResourceNotFoundException e, HttpServletRequest request) {

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.NOT_FOUND,
                "Resource not found",
                e.getMessage(),
                request,
                ErrorCode.RESOURCE_NOT_FOUND);
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(problemDetail);
    }

    @ExceptionHandler(DuplicateResourceException.class)
    public ResponseEntity<ProblemDetail> duplicateResourceHandler(DuplicateResourceException e, HttpServletRequest request) {

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.CONFLICT,
                "Conflict error",
                e.getMessage(),
                request,
                ErrorCode.DUPLICATE_RESOURCE);
        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> methodArgumentNotValidHandler(MethodArgumentNotValidException e, HttpServletRequest request) {

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid data",
                "One or more fields are invalids",
                request,
                ErrorCode.VALIDATION_ERROR);

        List<Errors> list = e.getBindingResult().
                getFieldErrors().
                stream().
                map(o -> new Errors(o.getField(), o.getDefaultMessage())).
                toList();

        problemDetail.setProperty("errors", list);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ProblemDetail> httpMessageNotReadableHandler(HttpMessageNotReadableException e, HttpServletRequest request) {

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid request body",
                "The request body contains invalid data",
                request,
                ErrorCode.MALFORMED_REQUEST);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ProblemDetail> businessRuleHandler(BusinessRuleException e, HttpServletRequest request) {

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                "Business rule violated",
                e.getMessage(),
                request,
                e.getCode()
        );
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT).body(problemDetail);
    }

    @ExceptionHandler({PropertyReferenceException.class, MethodArgumentTypeMismatchException.class})
    public ResponseEntity<ProblemDetail> propertyReferenceHandler(Exception e, HttpServletRequest request){

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.BAD_REQUEST,
                "Invalid parameter",
                "One or more request parameters are invalid",
                request,
                ErrorCode.INVALID_PARAMETER);

        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetail);
    }

    private ProblemDetail buildProblemDetail(HttpStatus httpStatus,
                                             String title,
                                             String detail,
                                             HttpServletRequest request,
                                             ErrorCode errorCode) {


        ProblemDetail problemDetail = ProblemDetail.forStatus(httpStatus);
        problemDetail.setTitle(title);
        problemDetail.setDetail(detail);
        problemDetail.setInstance(URI.create(request.getRequestURI()));
        problemDetail.setProperty("code", errorCode);
        return problemDetail;
    }

}
