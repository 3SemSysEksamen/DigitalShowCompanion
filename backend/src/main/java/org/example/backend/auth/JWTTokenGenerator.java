
package org.example.backend.security;

import io.jsonwebtoken.Jwts;
import org.example.backend.model.AppUser;
import org.example.backend.repository.userRepository.AppUserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.stream.Collectors;

@Component
public class JWTTokenGenerator {

    private final AppUserRepository appUserRepository;
    private final SecretKey secretKey;

    public JWTTokenGenerator(AppUserRepository appUserRepository, SecretKey jwtSecretKey) {
        this.appUserRepository = appUserRepository;
        this.secretKey = jwtSecretKey;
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
