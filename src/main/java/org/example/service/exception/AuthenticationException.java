package org.example.service.exception;

/** Thrown by the service layer. See {@link ServiceException}. */
public class AuthenticationException extends ServiceException {

    public AuthenticationException(String message) {
        super(message);
    }
}
