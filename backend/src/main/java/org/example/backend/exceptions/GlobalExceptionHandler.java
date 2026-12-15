package org.example.backend.exceptions;

import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.TypeMismatchException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import java.util.stream.Collectors;

/**
 * Samlet fejlhåndtering for alle REST-controllere.
 * <p>
 * Alle fejl returneres som {@link ProblemDetail} (RFC 9457) med content type
 * {@code application/problem+json}:
 * <pre>
 * { "status": 404, "title": "Ikke fundet", "detail": "Hunden med id 7 findes ikke.", "instance": "/api/..." }
 * </pre>
 * Frontenden ({@code ApiFetch.js}) læser {@code status} og {@code detail}.
 * <p>
 * Vi arver fra {@link ResponseEntityExceptionHandler}, så Springs egne MVC-fejl
 * (ukendt URL, forkert HTTP-metode, ulæselig body osv.) også bliver til ProblemDetail
 * med korrekt statuskode, i stedet for at ende i catch-all-handleren som 500.
 * <p>
 * Bemærk: Fejl fra Spring Security (401/403) opstår i filterkæden før controllerne
 * og kommer derfor ikke herind. De håndteres i {@code SecurityConfig}.
 */
@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    /** Alle "findes ikke"-fejl fra service-laget, fx {@code findOrThrow()}. */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ProblemDetail handleNotFound(ResourceNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.NOT_FOUND, ex.getMessage());
        problem.setTitle("Ikke fundet");
        if (ex.getCode() != null) {
            problem.setProperty("code", ex.getCode()); // ekstra felt i JSON: "code": "..."
        }
        return problem;
    }

    /** Fx {@code /api/showday/abc/ring}, hvor et tal var forventet. */
    @Override
    protected ResponseEntity<Object> handleTypeMismatch(TypeMismatchException ex, HttpHeaders headers,
                                                        HttpStatusCode status, WebRequest request) {
        String parameter = ex instanceof MethodArgumentTypeMismatchException m ? m.getName() : ex.getPropertyName();
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                "Ugyldig værdi '" + ex.getValue() + "' for '" + parameter + "'.");
        problem.setTitle("Ugyldig forespørgsel");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    /** @Valid på en request-body fejlede, fx manglende "entries" i et import-kald. */
    @Override
    protected ResponseEntity<Object> handleMethodArgumentNotValid(MethodArgumentNotValidException ex, HttpHeaders headers,
                                                                  HttpStatusCode status, WebRequest request) {
        String detail = ex.getBindingResult().getFieldErrors().stream()
                .map(FieldError::getDefaultMessage)
                .collect(Collectors.joining("; "));
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.BAD_REQUEST,
                detail.isBlank() ? "Ugyldig forespørgsel." : detail + ".");
        problem.setTitle("Ugyldig forespørgsel");
        return handleExceptionInternal(ex, problem, headers, HttpStatus.BAD_REQUEST, request);
    }

    /**
     * Sikkerhedsnet for alt, vi ikke har forudset. Den rigtige fejl logges med
     * stacktrace, men sendes aldrig til klienten, da den kan afsløre interne detaljer.
     */
    @ExceptionHandler(Exception.class)
    public ProblemDetail handleUnexpected(Exception ex, HttpServletRequest request) {
        log.error("Uventet fejl ved {} {}", request.getMethod(), request.getRequestURI(), ex);
        ProblemDetail problem = ProblemDetail.forStatusAndDetail(HttpStatus.INTERNAL_SERVER_ERROR,
                "Der opstod en uventet fejl på serveren.");
        problem.setTitle("Serverfejl");
        return problem;
    }
}
