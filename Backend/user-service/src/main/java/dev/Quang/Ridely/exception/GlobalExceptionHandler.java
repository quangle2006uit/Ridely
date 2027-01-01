package dev.Quang.Ridely.exception;

import dev.Quang.Ridely.dto.response.ErrorResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.LinkedHashMap;
import java.util.Map;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> handleAppException(AppException ex) {
        return toResponse(ex.getErrorCode());
    }

    // @Valid trên request body không hợp lệ: trả lỗi theo từng field
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(
            MethodArgumentNotValidException ex, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        Map<String, String> errors = new LinkedHashMap<>();
        ex.getBindingResult().getFieldErrors()
                .forEach(e -> errors.putIfAbsent(e.getField(), e.getDefaultMessage()));
        ErrorCode errorCode = ErrorCode.INVALID_REQUEST;
        ErrorResponse body = new ErrorResponse(errorCode.getCode(), errorCode.getMessage(), errors);
        return new ResponseEntity<>(body, headers, status);
    }

    // Các lỗi còn lại của Spring MVC (sai JSON, 404, 405, 415...): giữ nguyên HTTP status
    @Override
    protected ResponseEntity<Object> handleExceptionInternal(
            Exception ex, Object body, HttpHeaders headers, HttpStatusCode status, WebRequest request) {
        if (status.is5xxServerError()) {
            log.error("Spring MVC error", ex);
            return new ResponseEntity<>(ErrorResponse.of(ErrorCode.INTERNAL_ERROR), headers, status);
        }
        HttpStatus resolved = HttpStatus.resolve(status.value());
        String message = resolved != null ? resolved.getReasonPhrase() : ErrorCode.INVALID_REQUEST.getMessage();
        ErrorResponse response = new ErrorResponse(ErrorCode.INVALID_REQUEST.getCode(), message, null);
        return new ResponseEntity<>(response, headers, status);
    }

    private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.of(errorCode));
    }
}
