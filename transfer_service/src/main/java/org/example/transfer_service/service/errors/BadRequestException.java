package org.example.transfer_service.service.errors;

public class BadRequestException extends RuntimeException {
    public BadRequestException(String message) { super(message); }
}



