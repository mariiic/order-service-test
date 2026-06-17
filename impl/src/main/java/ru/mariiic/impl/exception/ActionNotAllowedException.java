package ru.mariiic.impl.exception;

import org.springframework.http.HttpStatus;

public class ActionNotAllowedException extends ServiceException {
    public ActionNotAllowedException(String message) {
        super(message, "action not allowed", HttpStatus.FORBIDDEN);
    }
}
