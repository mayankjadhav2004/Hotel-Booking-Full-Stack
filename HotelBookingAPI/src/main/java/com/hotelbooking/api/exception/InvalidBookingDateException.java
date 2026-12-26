package com.hotelbooking.api.exception;

import org.springframework.http.HttpStatus;

public class InvalidBookingDateException extends ApiException {
    public InvalidBookingDateException(String message) {
        super(HttpStatus.BAD_REQUEST, message);
    }
}
