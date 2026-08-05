package com.shopsphere.auth.exception;

import lombok.*;

import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.Map;

@Builder
@AllArgsConstructor
@Getter
public class ErrorResponse {
    private OffsetDateTime timestamp;
    private int status;
    private String error;
    private String message;
    private String path;
    private Map<String,String> validationErrors;
}
