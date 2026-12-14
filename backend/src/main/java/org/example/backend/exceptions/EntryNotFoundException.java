package org.example.backend.exceptions;

public class EntryNotFoundException extends ResourceNotFoundException {
    public EntryNotFoundException(String message) {
        super(message);
    }
}
