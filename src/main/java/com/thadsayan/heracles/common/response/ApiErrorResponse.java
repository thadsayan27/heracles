package com.thadsayan.heracles.common.response;

import lombok.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@Schema(description = "Error returned by the API")
public class ApiErrorResponse {
    private Instant timestamp;
    @Schema(description = "HTTP status code", example = "400")
    private int status;
    @Schema(description = "HTTP reason phrase", example = "Bad Request")
    private String message;
    @Schema(nullable = true) private String error;
    @Schema(nullable = true) private String path;
    @Schema(nullable = true) private List<FieldError> errors;

    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class FieldError {
        private String field;
        private String message;
    }
}