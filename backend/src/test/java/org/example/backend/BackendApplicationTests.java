package org.example.backend;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

// "ci"-profilen bruger H2 i hukommelsen, så testen aldrig forsøger at forbinde
// til dev-MySQL, uanset om den startes fra IntelliJ eller Maven.
// JWT_KEY skal stadig være sat som miljøvariabel.
@SpringBootTest
@ActiveProfiles("ci")
class BackendApplicationTests {

    @Test
    void contextLoads() {
    }

}
