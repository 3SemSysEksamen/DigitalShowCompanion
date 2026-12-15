package org.example.backend.exceptions;

public class JudgingNotFoundException extends ResourceNotFoundException {
    public JudgingNotFoundException(int dogShowingId) {
        super("Fremvisningen med id " + dogShowingId + " har ingen bedømmelse.");
    }
}
