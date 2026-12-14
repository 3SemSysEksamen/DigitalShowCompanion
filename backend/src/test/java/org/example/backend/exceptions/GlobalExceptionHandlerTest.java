package org.example.backend.exceptions;

import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import static org.hamcrest.Matchers.not;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

/**
 * Tester handleren isoleret med en lille test-controller, der kaster de fejl, vi vil
 * se oversat. Standalone MockMvc starter hverken Spring-context, database eller
 * Spring Security, så testen er hurtig og afhænger ikke af JWT_KEY.
 */
class GlobalExceptionHandlerTest {

    @RestController
    static class ThrowingController {
        @GetMapping("/test/dog/{dogId}")
        String dog(@PathVariable int dogId) {
            throw new DogNotFoundException(dogId);
        }

        @GetMapping("/test/catalogue/{showDayId}")
        String catalogue(@PathVariable int showDayId) {
            throw new CatalogueNotFoundException(showDayId);
        }

        @GetMapping("/test/boom")
        String boom() {
            throw new IllegalStateException("hemmelig intern detalje");
        }
    }

    private final MockMvc mockMvc = MockMvcBuilders
            .standaloneSetup(new ThrowingController())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void notFound_returns404WithMessageAsDetail() throws Exception {
        mockMvc.perform(get("/test/dog/7"))
                .andExpect(status().isNotFound())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_PROBLEM_JSON))
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.detail").value("Hunden med id 7 findes ikke."));
    }

    @Test
    void catalogueNotFound_includesCodeForFrontend() throws Exception {
        mockMvc.perform(get("/test/catalogue/9"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(CatalogueNotFoundException.CODE));
    }

    @Test
    void invalidNumberInPath_returns400() throws Exception {
        mockMvc.perform(get("/test/dog/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.detail").value("Ugyldig værdi 'abc' for 'dogId'."));
    }

    @Test
    void unexpectedError_returns500WithoutLeakingInternalMessage() throws Exception {
        mockMvc.perform(get("/test/boom"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.detail").value("Der opstod en uventet fejl på serveren."))
                .andExpect(content().string(not(containsString("hemmelig"))));
    }
}
