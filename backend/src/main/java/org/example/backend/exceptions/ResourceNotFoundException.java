package org.example.backend.exceptions;

/**
 * Fælles forælder for alle "findes ikke"-fejl.
 * <p>
 * {@link GlobalExceptionHandler} oversætter alle subklasser til HTTP 404 med
 * beskeden som {@code detail}. Beskeden vises direkte for brugeren i frontenden,
 * så den skal være på dansk og må ikke indeholde tekniske detaljer.
 */
public abstract class ResourceNotFoundException extends RuntimeException {
    protected ResourceNotFoundException(String message) {
        super(message);
    }

    /**
     * Fast kode, som frontenden kan reagere på, når en bestemt 404 skal vises
     * anderledes end andre. Sendes som {@code code} i ProblemDetail. null = ingen kode.
     */
    public String getCode() {
        return null;
    }
}
