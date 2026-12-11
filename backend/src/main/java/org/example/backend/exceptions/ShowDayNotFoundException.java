package org.example.backend.exceptions;

public class ShowDayNotFoundException extends ResourceNotFoundException {
    public ShowDayNotFoundException(int id) {
        super("Udstillingsdagen med id " + id + " findes ikke.");
    }
}
