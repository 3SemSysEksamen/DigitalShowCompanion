
package org.example.backend.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.example.backend.auth.SecurityConstants;
import org.example.backend.model.AppUser;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JWTTokenGenerator {

    private final AppUserRepository appUserRepository;

    private final SecretKey secretKey = Keys.hmacShaKeyFor(
            SecurityConstants.JWT_KEY.getBytes(StandardCharsets.UTF_8)
    );

    public JWTTokenGenerator(AppUserRepository appUserRepository) {
        this.appUserRepository = appUserRepository;
    }

    public String generateToken(Authentication authentication) {
        AppUser appUser = appUserRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new RuntimeException("Brugeren blev ikke fundet"));

        String appUserName = appUser.getName();

        String authorities = authentication.getAuthorities().stream()
                .map(authority -> authority.getAuthority())
                .collect(Collectors.joining(","));

        return Jwts.builder()
                .issuer("DigitalShowCompanion")
                .subject(authentication.getName())
                .claim("username", authentication.getName())
                .claim("app_user_name", appUserName)
                .claim("authorities", authorities)
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60))
                .signWith(secretKey)
                .compact();
    }
}
