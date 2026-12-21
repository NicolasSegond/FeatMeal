package com.fitmeal.ingredient.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsInAnyOrder;
import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fitmeal.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

@IntegrationTest
class IngredientIntegrationTests {

    @Autowired
    private MockMvc mockMvc;

    @ParameterizedTest
    @CsvSource({
        "poulet, Blanc de poulet",
        "POULET, Blanc de poulet",
        "pates, Pâtes crues",
        "Pâtes, Pâtes crues",
        "boeuf, Bœuf haché 5 %"
    })
    void rechercheSansTenirCompteDesMajusculesNiDesAccents(String texte, String nomAttendu) throws Exception {
        mockMvc.perform(get("/api/ingredients").param("nom", texte))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value(nomAttendu));
    }

    @Test
    void afficheLesMacrosEtLeRayon() throws Exception {
        mockMvc.perform(get("/api/ingredients").param("nom", "poulet"))
                .andExpect(jsonPath("$[0].calories100g").value(165))
                .andExpect(jsonPath("$[0].proteines100g").value(31))
                .andExpect(jsonPath("$[0].glucides100g").value(0))
                .andExpect(jsonPath("$[0].lipides100g").value(3.6))
                .andExpect(jsonPath("$[0].rayon").value("VIANDES_POISSONS"));
    }

    @Test
    void traiteLePourcentCommeUnCaractereOrdinaire() throws Exception {
        mockMvc.perform(get("/api/ingredients").param("nom", "0 %"))
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].nom").value("Fromage blanc 0 %"));
    }

    @Test
    void sansTexteListeLeReferentiel() throws Exception {
        mockMvc.perform(get("/api/ingredients")).andExpect(jsonPath("$", hasSize(20)));
    }

    @Test
    void renvoieUne404AuFormatCommun() throws Exception {
        mockMvc.perform(get("/api/ingredients/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.code").value(404))
                .andExpect(jsonPath("$.message").value("Ingrédient introuvable : 999999"))
                .andExpect(jsonPath("$.horodatage").isNotEmpty());
    }

    private static final String QUINOA = """
			{"nom": "Quinoa", "calories100g": 368, "proteines100g": 14, "glucides100g": 64, "lipides100g": 6,
			 "rayon": "EPICERIE", "uniteMesure": "GRAMME", "conditionnement": 500}
			""";

    @Test
    void creeUnIngredientEtLeRendTrouvable() throws Exception {
        var reponse = mockMvc.perform(post("/api/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QUINOA))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nom").value("Quinoa"))
                .andExpect(jsonPath("$.source").value("MANUEL"))
                .andReturn()
                .getResponse();

        var adresse = reponse.getHeader("Location");
        assertThat(adresse).matches(".*/api/ingredients/\\d+");
        mockMvc.perform(get(adresse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nom").value("Quinoa"))
                .andExpect(jsonPath("$.calories100g").value(368));
    }

    @Test
    void refuseUnNomExistantQuelleQueSoitLaCasse() throws Exception {
        mockMvc.perform(post("/api/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(QUINOA.replace("Quinoa", "blanc de POULET")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.code").value(409))
                .andExpect(jsonPath("$.message").value("Un ingrédient porte déjà ce nom : blanc de POULET"));
    }

    @Test
    void refuseDesDonneesInvalidesEnListantLesChamps() throws Exception {
        mockMvc.perform(post("/api/ingredients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
						{"nom": " ", "calories100g": -1, "proteines100g": 0, "glucides100g": 0, "lipides100g": 0,
						 "uniteMesure": "GRAMME"}
						"""))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs[*].champ", containsInAnyOrder("nom", "calories100g", "rayon")));
    }
}
