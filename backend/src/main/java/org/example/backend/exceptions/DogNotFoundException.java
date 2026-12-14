package org.example.backend.exceptions;

public class DogNotFoundException extends ResourceNotFoundException {
    public DogNotFoundException(int id) {
        super("Hunden med id " + id + " findes ikke.");
    }
}
