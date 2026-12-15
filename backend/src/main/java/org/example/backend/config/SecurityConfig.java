
package org.example.backend.config;

import org.example.backend.auth.filter.ApiKeyAuthenticationFilter;
import org.example.backend.auth.filter.JWTTokenGeneratorFilter;
import org.example.backend.auth.filter.JWTTokenValidatorFilter;
import io.jsonwebtoken.security.Keys;
import org.example.backend.auth.JWTTokenGenerator;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.HttpStatusEntryPoint;
import org.springframework.security.web.authentication.www.BasicAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * Nøglen, som JWT'er signeres og valideres med. Værdien kommer fra
     * {@code jwt.key} i application*.properties, som igen læser miljøvariablen
     * JWT_KEY. Mangler den, starter appen ikke.
     */
    @Bean
    public SecretKey jwtSecretKey(@Value("${jwt.key}") String jwtKey) {
        return Keys.hmacShaKeyFor(jwtKey.getBytes(StandardCharsets.UTF_8));
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            JWTTokenGenerator jwtTokenGenerator,
            SecretKey jwtSecretKey,
            @Value("${external.api-key:}") String externalApiKey) throws Exception {

        http
                .cors(Customizer.withDefaults())

                .csrf(csrf -> csrf.disable())

                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))

                .authenticationProvider(authenticationProvider)

                .addFilterAfter(
                        new JWTTokenGeneratorFilter(jwtTokenGenerator),
                        BasicAuthenticationFilter.class
                )

                .addFilterBefore(
                        new JWTTokenValidatorFilter(jwtSecretKey),
                        BasicAuthenticationFilter.class
                )

                // Import-API'et (/api/v1/**) bruger X-API-Key i stedet for JWT. Skal ligge
                // efter JWT-filteret, så det kan fjerne en JWT-login på /api/v1.
                .addFilterAfter(
                        new ApiKeyAuthenticationFilter(externalApiKey),
                        JWTTokenValidatorFilter.class
                )

                // Basic auth bruges kun til selve login-kaldet (/api/auth/login).
                // Egen entry point = rent 401 uden "WWW-Authenticate: Basic"-header,
                // så browseren ikke viser sin indbyggede login-popup.
                .httpBasic(basic -> basic.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                // Ingen formLogin: det er et REST-API, og formLogin kan redirecte til en
                // HTML-loginside, som frontenden så forsøger at parse som JSON.
                .exceptionHandling(ex -> ex.authenticationEntryPoint(
                        new HttpStatusEntryPoint(HttpStatus.UNAUTHORIZED)))

                .authorizeHttpRequests(auth -> auth
                        .requestMatchers("/api/auth/login").permitAll()
                        .requestMatchers("/api/showday/**").permitAll()
                        .requestMatchers("/api/show/**").permitAll()
                        .requestMatchers("/api/ring/**").permitAll()
                        .requestMatchers("/api/search/**").permitAll()
                        .requestMatchers("/actuator/health", "/error").permitAll()
                        .requestMatchers("/api/delays/**").permitAll()
                        .requestMatchers("/api/v1/**").hasRole("external")
                        .anyRequest().authenticated()
                );

        return http.build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {

        CorsConfiguration configuration = new CorsConfiguration();

        configuration.setAllowedOrigins(
                List.of("http://localhost:5173", "http://localhost:8081", "http://localhost:8080")
        );

        configuration.setAllowedMethods(
                List.of("GET", "POST", "PUT", "DELETE", "OPTIONS")
        );

        configuration.setAllowedHeaders(
                List.of("Authorization", "Content-Type")
        );

        configuration.setExposedHeaders(
                List.of("Authorization")
        );

        configuration.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source =
                new UrlBasedCorsConfigurationSource();

        source.registerCorsConfiguration("/**", configuration);

        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}
