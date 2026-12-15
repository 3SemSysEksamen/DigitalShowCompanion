package org.example.backend.config;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Login i deployment: browseren kalder https://<domæne>/api/auth/login, nginx videresender
 * til http://app:8080 med X-Forwarded-*-headere. Uden server.forward-headers-strategy
 * afviste CORS-tjekket kaldet med 403, før login overhovedet blev forsøgt.
 */
@SpringBootTest(properties = "seed.enabled=false")
@AutoConfigureMockMvc
@ActiveProfiles("ci")
class LoginBehindProxyTest {

    @Autowired
    MockMvc mockMvc;

    @Test
    void loginFromBrowserBehindNginx_isNotRejectedByCors() throws Exception {
        // Ukendt bruger: 401 betyder, at kaldet nåede login-tjekket. 403 ville være CORS-afvisning.
        mockMvc.perform(post("/api/auth/login")
                        .header("Host", "dsc.example.dk")
                        .header("X-Forwarded-Proto", "https")
                        .header("Origin", "https://dsc.example.dk")
                        .header("Authorization", "Basic dWtlbmR0QGRray50ZXN0OmZvcmtlcnQ="))
                .andExpect(status().isUnauthorized());
    }
}
