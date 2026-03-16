package com.demo.payment.gateway.exception;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingRequestHeaderException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import java.util.HashMap;
import java.util.List;

@ControllerAdvice
@Slf4j
public class CommonExceptionHandler {

    public static final String EVENT_PROCESSING_EXCEPTION_MESSAGE =
        "The payment event is not found";
    public static final String ACQUIRING_BANK_SERVER_ERROR_EXCEPTION_MESSAGE =
        "The acquiring bank responded with some errors";
    public static final String ACQUIRING_BANK_BAD_REQUEST_EXCEPTION_MESSAGE =
        "The acquiring bank responded with bad request";
    public static final String IDEMPOTENCY_KEY_CONFLICT_EXCEPTION_MESSAGE =
        "A request with the same key is being processed";
    public static final String IDEMPOTENCY_KEY_UNPROCESSABLE_CONTENT_EXCEPTION_MESSAGE =
        "The key is already being used for a different request payload ";
    public static final String METHOD_ARGUMENT_NOT_VALID_EXCEPTION_MESSAGE =
        "One or more fields are invalid";

    @ExceptionHandler(EventProcessingException.class)
    public ResponseEntity<ProblemDetail> handleEventProcessingException(
        EventProcessingException ex) {
        log.warn("Handle EventProcessingException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND)
            .body(buildProblemDetail(
                HttpStatus.NOT_FOUND, EVENT_PROCESSING_EXCEPTION_MESSAGE));
    }

    @ExceptionHandler(AcquiringBank5xxErrorException.class)
    public ResponseEntity<ProblemDetail> handleAcquiringBankHttpErrorException(
        AcquiringBank5xxErrorException ex) {
        log.warn("Handle AcquiringBank5xxErrorException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE)
            .body(buildProblemDetail(
                HttpStatus.SERVICE_UNAVAILABLE, ACQUIRING_BANK_SERVER_ERROR_EXCEPTION_MESSAGE));
    }

    @ExceptionHandler(AcquiringBank4xxErrorException.class)
    public ResponseEntity<ProblemDetail> handleAcquiringBankHttpErrorException(
        AcquiringBank4xxErrorException ex) {
        log.warn("Handle AcquiringBank4xxErrorException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
            .body(buildProblemDetail(
                HttpStatus.BAD_REQUEST, ACQUIRING_BANK_BAD_REQUEST_EXCEPTION_MESSAGE));
    }

    @ExceptionHandler(IdempotentRequestConflictException.class)
    public ResponseEntity<ProblemDetail> handleAcquiringBankHttpErrorException(
        IdempotentRequestConflictException ex) {
        log.warn("Handle IdempotentRequestConflictException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.CONFLICT)
            .body(buildProblemDetail(
                HttpStatus.CONFLICT, IDEMPOTENCY_KEY_CONFLICT_EXCEPTION_MESSAGE));
    }

    @ExceptionHandler(IdempotentRequestUnprocessableContentException.class)
    public ResponseEntity<ProblemDetail> handleAcquiringBankHttpErrorException(
        IdempotentRequestUnprocessableContentException ex) {
        log.warn("Handle IdempotentRequestUnprocessableContentException: {}", ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNPROCESSABLE_CONTENT)
            .body(buildProblemDetail(
                HttpStatus.UNPROCESSABLE_CONTENT,
                IDEMPOTENCY_KEY_UNPROCESSABLE_CONTENT_EXCEPTION_MESSAGE));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ProblemDetail> handleMethodArgumentNotValidException(
        MethodArgumentNotValidException ex) {
        log.warn("Handle MethodArgumentNotValidException: {}", ex.getMessage());
        var errors = filterErrors(ex.getBindingResult().getFieldErrors());
        var problemDetails = buildProblemDetail(
            HttpStatus.BAD_REQUEST, METHOD_ARGUMENT_NOT_VALID_EXCEPTION_MESSAGE);
        problemDetails.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetails);
    }

    @ExceptionHandler(MissingRequestHeaderException.class)
    public ResponseEntity<ProblemDetail> handleMissingRequestHeaderException(
        MissingRequestHeaderException ex) {
        log.warn("Handle MissingRequestHeaderException: {}", ex.getMessage());
        var errors = List.of(new FieldError(ex.getHeaderName(), ex.getHeaderName(), ex.getMessage()));
        var problemDetails = buildProblemDetail(
            HttpStatus.BAD_REQUEST, METHOD_ARGUMENT_NOT_VALID_EXCEPTION_MESSAGE);
        problemDetails.setProperty("errors", errors);
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(problemDetails);
    }

    private ProblemDetail buildProblemDetail(HttpStatus httpStatus, String message) {
        return ProblemDetail.forStatusAndDetail(httpStatus, message);
    }

    private List<HashMap<String, String>> filterErrors(List<FieldError> errors) {
        return errors.stream().map(error -> {
            var fieldError = new HashMap<String, String>();
            fieldError.put("field", error.getField());
            fieldError.put("message", error.getDefaultMessage());
            return fieldError;
        }).toList();
    }
}
