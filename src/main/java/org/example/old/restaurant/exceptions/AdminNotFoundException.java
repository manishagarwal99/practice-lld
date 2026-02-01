package org.example.old.restaurant.exceptions;


public class AdminNotFoundException extends RuntimeException {
    private ErrorCode errorCode;

    public AdminNotFoundException(ErrorCode errorCode, String s) {
        super(s);
        this.errorCode = errorCode;
    }

    public ErrorCode getErrorCode() {
        return errorCode;
    }
}
