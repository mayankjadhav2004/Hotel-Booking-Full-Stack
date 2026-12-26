package com.hotelbooking.api.exception;

import org.springframework.http.HttpStatus;

public class BookingNotAvailableException extends ApiException {
    public BookingNotAvailableException(String message) {
        super(HttpStatus.CONFLICT, message);
    }
}
