package com.example.motel.exception;

import com.example.motel.dto.res.ResponseDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@Slf4j
@RestControllerAdvice
public class GlobalControllerAdvice {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ResponseDto> handleAppException(AppException ex) {
        return ResponseEntity.status(ex.getCode()).body(new ResponseDto(ex.getCode(), ex.getMessage(), null));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ResponseDto> handleValidationException(MethodArgumentNotValidException ex) {
        String message = ex.getBindingResult().getFieldErrors().stream()
                .map(error -> error.getDefaultMessage())
                .findFirst()
                .orElse("Dữ liệu không hợp lệ");
        return ResponseEntity.badRequest().body(new ResponseDto(400, message, null));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ResponseDto> handleUnreadable(HttpMessageNotReadableException ex) {
        return ResponseEntity.badRequest().body(new ResponseDto(400, "Dữ liệu không hợp lệ", null));
    }

    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<ResponseDto> handleDenied(AuthorizationDeniedException ex) {
        return ResponseEntity.status(403).body(new ResponseDto(403, "Bạn không có quyền thực hiện thao tác này", null));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ResponseDto> handleUnexpected(Exception ex) {
        log.error(ex.getMessage(), ex);
        return ResponseEntity.internalServerError().body(new ResponseDto(500, "Lỗi hệ thống", null));
    }
}
