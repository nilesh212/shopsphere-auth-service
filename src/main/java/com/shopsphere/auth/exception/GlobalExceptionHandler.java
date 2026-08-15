package com.shopsphere.auth.exception;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.time.OffsetDateTime;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleGenericException(Exception exception, HttpServletRequest request){
        log.error(
                "Unhandled exception while processing [{}]",
                request.getRequestURI(),
                exception
        );
        String message =  "An unexpected error occurred. Please contact support.";
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(buildErrorResponse( HttpStatus.INTERNAL_SERVER_ERROR, message,request));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationException(MethodArgumentNotValidException exception, HttpServletRequest request){

        Map<String,String> validationErrors = exception.getBindingResult().getFieldErrors()
                .stream()
                    .collect(Collectors.toMap(
                        FieldError::getField,
                        FieldError::getDefaultMessage,
                        (existing,replacement) -> existing
                ));
        log.warn(
                "Validation failed for endpoint [{}]: {}",
                request.getRequestURI(),
                validationErrors
        );

        ErrorResponse response = ErrorResponse.builder()
                .message("Validation Failed.")
                .status(HttpStatus.BAD_REQUEST.value())
                .error(HttpStatus.BAD_REQUEST.getReasonPhrase())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .validationErrors(validationErrors)
                .build();
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(response);
    }

    @ExceptionHandler(DuplicateEmailException.class)
    public ResponseEntity<ErrorResponse> handleDuplicateEmailException(DuplicateEmailException exception, HttpServletRequest request){
        log.warn(
                "Duplicate email registration attempt: {}",
                exception.getMessage()
        );
        String message = exception.getMessage();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(buildErrorResponse( HttpStatus.CONFLICT,message,request));
    }

    @ExceptionHandler(DuplicatePhoneNumberException.class)
    public ResponseEntity<ErrorResponse> handleDuplicatePhoneNumberException(DuplicatePhoneNumberException exception, HttpServletRequest request){
        log.warn(
                "Duplicate phone registration attempt: {}",
                exception.getMessage()
        );
        String message = exception.getMessage();
        return ResponseEntity.status(HttpStatus.CONFLICT).body(buildErrorResponse( HttpStatus.CONFLICT,message,request));
    }

    private ErrorResponse buildErrorResponse( HttpStatus httpStatus, String message, HttpServletRequest request){
        return ErrorResponse.builder()
                .message(message)
                .status(httpStatus.value())
                .error(httpStatus.getReasonPhrase())
                .timestamp(OffsetDateTime.now())
                .path(request.getRequestURI())
                .build();
    }

}
