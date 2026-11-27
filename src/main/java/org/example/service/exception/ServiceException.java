package org.example.service.exception;

/** Base class of all errors that the service layer reports to the CLI. */
public class ServiceException extends RuntimeException {

    public ServiceException(String message) {
        super(message);
    }
}
