package org.example.backend.exceptions;

public class RingNotFoundException extends ResourceNotFoundException {
    public RingNotFoundException(int id) {
        super("Ringen med id " + id + " findes ikke.");
    }
}
