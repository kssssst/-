package com.example.market.exception;

public class LicenseBlockedException extends RuntimeException {
    public LicenseBlockedException(String message) {
        super(message);
    }
}