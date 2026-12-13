package com.roommate.roommate_backend.exception;

public class NotOwnerException extends RuntimeException {

    public NotOwnerException(String message) {
        super(message);
    }
}