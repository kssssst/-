package com.example.market.exception;

public class LicenseAlreadyActivatedException extends RuntimeException {
    public LicenseAlreadyActivatedException(String message) {
        super(message);
    }
}