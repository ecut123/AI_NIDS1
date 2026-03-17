package com.example.nids.common.exception;

import com.example.nids.common.dto.ApiResult;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(IllegalArgumentException.class)
    public ApiResult<?> handleIllegalArgument(IllegalArgumentException ex) {
        return ApiResult.fail(ex.getMessage());
    }

    @ExceptionHandler(RuntimeException.class)
    public ApiResult<?> handleRuntime(RuntimeException ex) {
        String message = ex.getMessage() == null ? "Business exception" : ex.getMessage();
        return ApiResult.fail(message);
    }

    @ExceptionHandler(Exception.class)
    public ApiResult<?> handleException(Exception ex) {
        return ApiResult.fail("Internal server error");
    }
}
