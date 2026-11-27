package org.example.service.exception;

/** Thrown by the service layer. See {@link ServiceException}. */
public class AccessDeniedException extends ServiceException {

    public AccessDeniedException(String message) {
        super(message);
    }
}
