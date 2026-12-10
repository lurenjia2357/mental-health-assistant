package org.example.mental_health_assistant_server.common;

import org.example.mental_health_assistant_server.exception.BusinessException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.stream.Collectors;

@RestControllerAdvice
public class GlobalExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ReturnResult<String> handleMethodArgumentNotValidException(MethodArgumentNotValidException e) {
        String message
                = e
                .getBindingResult()
                .getFieldErrors()
                .stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining(", "));

        return ReturnResult.error(message);
    }

    @ExceptionHandler(BusinessException.class)
    public ReturnResult<String> handleBusinessException(BusinessException e) {
        return ReturnResult.error(e.getMessage());
    }

    @ExceptionHandler(Exception.class)
    public ReturnResult<String> handleException(Exception e) {
        return ReturnResult.error("系统发生未被捕获的异常：" + e.getMessage());
    }
}
