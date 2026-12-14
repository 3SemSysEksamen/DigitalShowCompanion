package org.example.backend.exceptions;

public class ShowNotFoundException extends ResourceNotFoundException {
    public ShowNotFoundException(int id) {
        super("Udstillingen med id " + id + " findes ikke.");
    }
}
