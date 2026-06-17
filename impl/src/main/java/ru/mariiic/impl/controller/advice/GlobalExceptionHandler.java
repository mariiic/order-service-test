package ru.mariiic.impl.controller.advice;

import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.mariiic.api.response.ErrorResponse;
import ru.mariiic.api.response.ValidationError;
import ru.mariiic.api.response.Violation;
import ru.mariiic.impl.exception.AppException;

import java.util.List;

@ControllerAdvice
@Slf4j
public class GlobalExceptionHandler {
    @ExceptionHandler(AppException.class)
    public ResponseEntity<ErrorResponse> onAppException(AppException e) {
        if (e.getHttpStatus().is5xxServerError()){
            log.error("server error: code={}, message={}", e.getErrorCode(), e.getMessage(), e);
        }
        if (e.getHttpStatus().is4xxClientError()){
            log.warn("client error: code={}, message={}", e.getErrorCode(), e.getMessage());
        }
        ErrorResponse errorResponse = new ErrorResponse(e.getErrorCode(), e.getMessage());
        return ResponseEntity.status(e.getHttpStatus()).body(errorResponse);
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationError> onMethodArgumentNotValidException(MethodArgumentNotValidException e){
        List<Violation> violations = e.getBindingResult().getFieldErrors().stream()
                .map(error -> new Violation(error.getField(), error.getDefaultMessage()))
                .toList();
        return ResponseEntity.badRequest().body(new ValidationError(violations));
    }

}
