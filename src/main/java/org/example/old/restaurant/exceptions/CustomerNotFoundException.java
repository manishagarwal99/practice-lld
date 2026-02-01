package org.example.old.restaurant.exceptions;

public class CustomerNotFoundException extends RuntimeException {
    ErrorCode errorCode;
    public CustomerNotFoundException(ErrorCode errorCode, String s) {
        super(s);
        this.errorCode = errorCode;
    }
}
