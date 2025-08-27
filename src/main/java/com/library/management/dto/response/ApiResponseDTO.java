package com.library.management.dto.response;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.annotation.JsonRawValue;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Standard API Response wrapper for all endpoints
 * 
 * @author Library Management Team
 * @version 1.0.0
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ApiResponseDTO<T> {

    private boolean success;
    private String message;
    private T data;
    private List<String> errors;
    private LocalDateTime timestamp;
    private String path;

    // NEW: chứa toàn bộ câu lệnh truy vấn (SQL/JPQL) bạn muốn trả ra
    @JsonInclude(JsonInclude.Include.ALWAYS)
    @JsonRawValue
    private String query;
    /**
     * Success response with data
     */
    public static <T> ApiResponseDTO<T> success(T data, String message) {
        return new ApiResponseDTO<>(true, message, data, null, LocalDateTime.now(), null, null);
    }

    /**
     * Success response without data
     */
    public static <T> ApiResponseDTO<T> success(String message) {
        return new ApiResponseDTO<>(true, message, null, null, LocalDateTime.now(), null, null);
    }

    /**
     * Error response with multiple errors
     */
    public static <T> ApiResponseDTO<T> error(String message, List<String> errors) {
        return new ApiResponseDTO<>(false, message, null, errors, LocalDateTime.now(), null, null);
    }

    /**
     * Error response with single error
     */
    public static <T> ApiResponseDTO<T> error(String message) {
        return new ApiResponseDTO<>(false, message, null, null, LocalDateTime.now(), null, null);
    }

    /**
     * Set request path
     */
    public ApiResponseDTO<T> withPath(String path) {
        this.path = path;
        return this;
    }

    /** NEW: Set query (fluent) */
    public ApiResponseDTO<T> withQuery(String query) {
        this.query = query;
        return this;
    }
}