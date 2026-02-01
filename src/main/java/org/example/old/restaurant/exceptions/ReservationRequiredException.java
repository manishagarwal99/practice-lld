package org.example.old.restaurant.exceptions;

public class ReservationRequiredException extends RuntimeException{
    ErrorCode errorCode;
    public ReservationRequiredException(ErrorCode errorCode){
        super();
    }
}
