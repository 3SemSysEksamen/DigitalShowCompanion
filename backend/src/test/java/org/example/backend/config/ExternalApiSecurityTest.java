package org.example.backend.config;

import io.jsonwebtoken.Jwts;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import javax.crypto.SecretKey;
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Import-API'et (/api/v1/**) kræver X-API-Key. JWT-login giver ikke adgang, heller ikke for admin.
 * Nøglen kommer fra application-ci.properties.
 */
@SpringBootTest(properties = "seed.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("ci")
class ExternalApiSecurityTest {

    private static final String CI_KEY = "ci-test-external-key-ikke-hemmelig";

    @Autowired MockMvc mockMvc;
    @Autowired SecretKey jwtSecretKey;

    private MockHttpServletRequestBuilder emptyImport() {
        return put("/api/v1/entries")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"entries\":[]}");
    }

    @Test
    void withoutKey_returns401() throws Exception {
        mockMvc.perform(emptyImport()).andExpect(status().isUnauthorized());
    }

    @Test
    void withWrongKey_returns401() throws Exception {
        mockMvc.perform(emptyImport().header("X-API-Key", "forkert-noegle"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void withCorrectKey_returns200() throws Exception {
        mockMvc.perform(emptyImport().header("X-API-Key", CI_KEY))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.created").value(0));
    }

    @Test
    void withAdminJwtButNoKey_returns401() throws Exception {
        // Samme slags token, som /api/auth/login udsteder til admin
        String jwt = Jwts.builder()
                .subject("admin@dkk.test")
                .claim("username", "admin@dkk.test")
                .claim("authorities", "ROLE_admin")
                .issuedAt(new Date())
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(jwtSecretKey)
                .compact();

        mockMvc.perform(emptyImport().header("Authorization", "Bearer " + jwt))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void withCorrectKeyButMissingEntries_returns400() throws Exception {
        mockMvc.perform(put("/api/v1/entries")
                        .header("X-API-Key", CI_KEY)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }
}
