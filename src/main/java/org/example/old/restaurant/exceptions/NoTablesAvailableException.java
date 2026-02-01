package org.example.old.restaurant.exceptions;

public class NoTablesAvailableException extends RuntimeException {
    ErrorCode errorCode;
    public NoTablesAvailableException(ErrorCode errorCode, String s) {
        super(s);
        this.errorCode  = errorCode;
    }
}
