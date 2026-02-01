package org.example.old.restaurant.exceptions;

public enum ErrorCode {
    NOTFOUND(404),
    NO_TABLES_AVAILABLE(101),
    NO_RESERVATION(102);

    ErrorCode(int errorCode) {
    }
}
