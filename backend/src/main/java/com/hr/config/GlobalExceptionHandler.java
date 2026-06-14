package com.hr.config;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.HashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(RuntimeException e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        response.put("error", "RuntimeException");

        HttpStatus status = HttpStatus.INTERNAL_SERVER_ERROR;
        String msg = e.getMessage();
        if (msg != null && (msg.contains("不存在") || msg.contains("未找到") || msg.contains("not found"))) {
            status = HttpStatus.NOT_FOUND;
        } else if (msg != null && (msg.contains("已存在") || msg.contains("冲突"))) {
            status = HttpStatus.CONFLICT;
        } else if (msg != null && (msg.contains("无权限") || msg.contains("权限") || msg.contains("权限"))) {
            status = HttpStatus.FORBIDDEN;
        }

        return ResponseEntity.status(status).body(response);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleException(Exception e) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", e.getMessage());
        response.put("error", e.getClass().getSimpleName());
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }
}