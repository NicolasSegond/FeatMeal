package com.fitmeal.common.error;

/** Ressource inexistante : traduite en 404 par {@link GlobalExceptionHandler}. */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
