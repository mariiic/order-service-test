package ru.mariiic.impl.exception;

import lombok.Getter;
import org.springframework.http.HttpStatus;

@Getter
public class ServiceException extends AppException {
    public ServiceException(String message, String errorCode, HttpStatus httpStatus) {
        super(message, errorCode,  httpStatus);
    }
    public ServiceException(String message, String errorCode, HttpStatus httpStatus, Throwable cause) {
        super(message, cause, errorCode, httpStatus);
    }
}
