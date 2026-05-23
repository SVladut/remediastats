package com.example.remediaStats.common.response;

import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
public class ApiResponse<T> {
    private boolean success;
    private String message;
    private T data;
    private int statusCode;

    public ApiResponse(boolean success, String message, T data, int statusCode) {
        this.success = success;
        this.message = message;
        this.data = data;
        this.statusCode = statusCode;
    }

    public static <T> ApiResponse<T> ok(T data, String message) {
        return new ApiResponse<T>(true, message, data, 200);
    }

    public static <T> ApiResponse<T> ok(T data) {
        return new ApiResponse<T>(true, "Succes", data, 200);
    }

    public static <T> ApiResponse<T> created(T data) {
        return new ApiResponse<T>(true, "Resursă creată", data, 201);
    }

    public static <T> ApiResponse<T> error(String message, int statusCode) {
        return new ApiResponse<T>(false, message, null, statusCode);
    }
}