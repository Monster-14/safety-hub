package com.safetyhub.exception;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.multipart.MaxUploadSizeExceededException;

import com.safetyhub.common.Result;

import lombok.extern.slf4j.Slf4j;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(ApiException.class)
    public ResponseEntity<Result<Void>> api(ApiException exception) {
        int status = exception.code().status();
        return ResponseEntity.status(status).body(Result.error(status, exception.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Result<Void>> validation(MethodArgumentNotValidException exception) {
        String message = exception.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getField() + " " + error.getDefaultMessage())
                .findFirst()
                .orElse("请求参数不正确");
        return ResponseEntity.badRequest().body(Result.error(ErrorCode.VALIDATION_ERROR.status(), message));
    }

    @ExceptionHandler({HttpMessageNotReadableException.class, MaxUploadSizeExceededException.class})
    public ResponseEntity<Result<Void>> badRequest(Exception exception) {
        String message = exception instanceof MaxUploadSizeExceededException ? "文件超过大小限制" : "请求格式不正确";
        return ResponseEntity.badRequest().body(Result.error(ErrorCode.VALIDATION_ERROR.status(), message));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Result<Void>> denied(AccessDeniedException exception) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Result.error(ErrorCode.FORBIDDEN.status(), "没有访问权限"));
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<Result<Void>> conflict(DataIntegrityViolationException exception) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(Result.error(ErrorCode.CONFLICT.status(), "数据冲突，请检查是否重复"));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Result<Void>> unknown(Exception exception) {
        log.error("未处理的请求错误", exception);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Result.error(ErrorCode.INTERNAL_ERROR.status(), "服务器暂时无法完成请求"));
    }
}
