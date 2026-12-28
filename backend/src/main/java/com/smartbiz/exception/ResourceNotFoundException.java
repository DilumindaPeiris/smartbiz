package com.smartbiz.exception;

/**
 * Thrown when a requested entity (product, customer, invoice, etc.) does not exist
 * or does not belong to the logged-in user's business.
 */
public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String message) {
        super(message);
    }
}
