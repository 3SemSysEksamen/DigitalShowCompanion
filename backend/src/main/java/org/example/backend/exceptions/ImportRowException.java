package org.example.backend.exceptions;

/**
 * En enkelt række i en import-batch er ugyldig. Fanges af import-servicen og
 * rapporteres i svarets errors-liste, så resten af batchen stadig importeres.
 * Beskeden sendes til det eksterne system og skal derfor være forståelig på dansk.
 */
public class ImportRowException extends RuntimeException {
    public ImportRowException(String message) {
        super(message);
    }
}
