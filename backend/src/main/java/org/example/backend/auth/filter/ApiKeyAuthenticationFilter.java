package org.example.backend.auth.filter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

/**
 * Login for eksterne systemer (fx DKK) på import-API'et under {@code /api/v1/**}.
 * <p>
 * Systemet sender den aftalte nøgle i headeren {@code X-API-Key}. Passer den, sættes en
 * Authentication med rollen {@code ROLE_external}. Passer den ikke (eller er der ingen nøgle
 * konfigureret), ryddes en eventuel JWT-login, så heller ikke admin-brugere kommer ind på
 * /api/v1 uden nøglen. Spring Security svarer så 401.
 * <p>
 * Filteret gælder kun /api/v1/**. Alle andre kald går uændret videre.
 */
public class ApiKeyAuthenticationFilter extends OncePerRequestFilter {

    public static final String API_KEY_HEADER = "X-API-Key";
    public static final String PATH_PREFIX = "/api/v1/";
    static final String PRINCIPAL = "external-api";

    /** SHA-256 af den konfigurerede nøgle. null = ingen nøgle sat, alt afvises. */
    private final byte[] expectedKeyHash;

    public ApiKeyAuthenticationFilter(String configuredKey) {
        this.expectedKeyHash = (configuredKey == null || configuredKey.isBlank())
                ? null
                : sha256(configuredKey);
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain) throws ServletException, IOException {
        if (keyMatches(request.getHeader(API_KEY_HEADER))) {
            var auth = new UsernamePasswordAuthenticationToken(
                    PRINCIPAL, null, AuthorityUtils.createAuthorityList("ROLE_external"));
            SecurityContextHolder.getContext().setAuthentication(auth);
        } else {
            // Forkert eller manglende nøgle: en gyldig JWT må ikke give adgang her.
            SecurityContextHolder.clearContext();
        }
        filterChain.doFilter(request, response);
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        // Request-URI uden context path: servletPath er tom i MockMvc og afhænger af servlet-mapping
        String path = request.getRequestURI().substring(request.getContextPath().length());
        return !path.startsWith(PATH_PREFIX);
    }

    private boolean keyMatches(String providedKey) {
        if (expectedKeyHash == null || providedKey == null || providedKey.isEmpty()) {
            return false;
        }
        // Begge sider hashes først, så sammenligningen i konstant tid også skjuler længden.
        return MessageDigest.isEqual(expectedKeyHash, sha256(providedKey));
    }

    private static byte[] sha256(String value) {
        try {
            return MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 er ikke tilgængelig", e);
        }
    }
}
