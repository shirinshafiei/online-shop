package org.example.service.exception;

/** Thrown by the service layer. See {@link ServiceException}. */
public class ValidationException extends ServiceException {

    public ValidationException(String message) {
        super(message);
    }
}
