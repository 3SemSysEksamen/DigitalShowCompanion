package org.example.backend.exceptions;

public class AppUserNotFoundException extends ResourceNotFoundException {
    public AppUserNotFoundException(int id) {
        super("Brugeren med id " + id + " findes ikke.");
    }

    public AppUserNotFoundException(String email) {
        super("Brugeren " + email + " findes ikke.");
    }
}
