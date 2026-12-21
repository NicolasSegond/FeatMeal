package com.fitmeal.common.error;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

class GlobalExceptionHandlerTests {

    private final MockMvc mockMvc = MockMvcBuilders.standaloneSetup(new ControleurFactice())
            .setControllerAdvice(new GlobalExceptionHandler())
            .build();

    @Test
    void listeLesChampsInvalides() throws Exception {
        mockMvc.perform(post("/factice").contentType(MediaType.APPLICATION_JSON).content("{\"quantite\": -5}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.horodatage").isNotEmpty())
                .andExpect(jsonPath("$.champs[0].champ").value("quantite"))
                .andExpect(jsonPath("$.champs[0].message").isNotEmpty());
    }

    @Test
    void renvoieUne400SurUnJsonIllisible() throws Exception {
        mockMvc.perform(post("/factice").contentType(MediaType.APPLICATION_JSON).content("{"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.code").value(400))
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void neDivulguePasLeDetailDUneErreurInattendue() throws Exception {
        mockMvc.perform(get("/factice"))
                .andExpect(status().isInternalServerError())
                .andExpect(jsonPath("$.message").value("Erreur interne du serveur"));
    }

    record Requete(@Positive double quantite) {}

    @RestController
    static class ControleurFactice {

        @PostMapping("/factice")
        void valider(@Valid @RequestBody Requete requete) {}

        @GetMapping("/factice")
        void planter() {
            throw new IllegalStateException("détail interne");
        }
    }
}
