package org.example.service.exception;

/** Thrown by the service layer. See {@link ServiceException}. */
public class NotFoundException extends ServiceException {

    public NotFoundException(String message) {
        super(message);
    }
}
