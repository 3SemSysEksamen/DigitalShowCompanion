package org.example.backend.exceptions;

public class DogShowingNotFoundException extends ResourceNotFoundException {
    public DogShowingNotFoundException(int id) {
        super("Fremvisningen (dogShowing) med id " + id + " findes ikke.");
    }

    public DogShowingNotFoundException(String message) {
        super(message);
    }
}
