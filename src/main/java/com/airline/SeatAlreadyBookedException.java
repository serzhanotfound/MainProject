package com.airline;

public class SeatAlreadyBookedException extends IllegalStateException {
    
    public SeatAlreadyBookedException(String message){
        super(message);
    }
}
