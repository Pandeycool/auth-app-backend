package com.substring.auth.auth_app_backend.exceptions;

public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {

        super(message);
    }
    public ResourceNotFoundException(){//contructor overloading if nothing is passed then iske andr waala message will be printed
        super("Resource not found!!");
    }
}
