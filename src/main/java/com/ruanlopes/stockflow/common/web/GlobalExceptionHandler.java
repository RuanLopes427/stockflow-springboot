package com.ruanlopes.stockflow.common.web;

import com.ruanlopes.stockflow.common.exception.BusinessRuleException;
import com.ruanlopes.stockflow.common.exception.DuplicateResourceException;
import com.ruanlopes.stockflow.common.exception.ErrorCode;
import com.ruanlopes.stockflow.common.exception.ResourceNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.core.PropertyReferenceException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.orm.ObjectOptimisticLockingFailureException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;

import java.net.URI;
import java.util.List;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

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

    @ExceptionHandler(ObjectOptimisticLockingFailureException.class)
    public ResponseEntity<ProblemDetail> concurrencyConflictErrorHandler(ObjectOptimisticLockingFailureException e, HttpServletRequest request){
        ProblemDetail problemDetail =  buildProblemDetail(
                HttpStatus.CONFLICT,
                "Concurrency Conflict",
                "This resource was modified by another request. Please try again.",
                request,
                ErrorCode.CONCURRENCY_CONFLICT
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ProblemDetail> dataIntegrityViolationHandler(DataIntegrityViolationException e, HttpServletRequest request){

        log.error("Data integrity violation: ", e);

        ProblemDetail problemDetail = buildProblemDetail(
                HttpStatus.CONFLICT,
                "Data conflict",
                "The request conflicts with existing data.",
                request,
                ErrorCode.DATABASE_RULE_VIOLATED
        );

        return ResponseEntity.status(HttpStatus.CONFLICT).body(problemDetail);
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
