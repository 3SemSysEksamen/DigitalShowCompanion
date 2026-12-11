package org.example.backend.exceptions;

public class BreedNotFoundException extends ResourceNotFoundException {
    public BreedNotFoundException(int id) {
        super("Racen med id " + id + " findes ikke.");
    }
}
