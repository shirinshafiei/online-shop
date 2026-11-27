package org.example.service.exception;

/** Thrown by the service layer. See {@link ServiceException}. */
public class DuplicateException extends ServiceException {

    public DuplicateException(String message) {
        super(message);
    }
}
