package org.example.mental_health_assistant_server.exception;

import lombok.Getter;
import org.example.mental_health_assistant_server.common.StatusCode;

@Getter
public class BusinessException extends RuntimeException {
    private final String code;

    public BusinessException(String message) {
        super(message);
        this.code = StatusCode.ERROR.getCode();
    }

    public BusinessException(StatusCode statusCode) {
        super(statusCode.getMessage());
        this.code = statusCode.getCode();
    }

    public BusinessException(String code, String message) {
        super(message);
        this.code = code;
    }
}
