package com.fitmeal.armoire.controller;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import com.fitmeal.IntegrationTest;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;
import tools.jackson.databind.json.JsonMapper;

@IntegrationTest
class ArmoireIntegrationTests {

    private static final LocalDate DANS_UN_MOIS = LocalDate.now().plusMonths(1);

    @Autowired
    private MockMvc mockMvc;

    @Test
    void ajouteUnProduitEtLeRendConsultable() throws Exception {
        var reponse = ajouter(idDe("Riz blanc cru"), "500", DANS_UN_MOIS)
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nomIngredient").value("Riz blanc cru"))
                .andExpect(jsonPath("$.quantiteDisponible").value(500))
                .andExpect(jsonPath("$.uniteMesure").value("GRAMME"))
                .andExpect(jsonPath("$.datePeremption").value(DANS_UN_MOIS.toString()))
                .andReturn()
                .getResponse();

        var adresse = reponse.getHeader("Location");
        assertThat(adresse).matches(".*/api/armoire/\\d+");
        mockMvc.perform(get(adresse))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantiteDisponible").value(500));
    }

    @Test
    void additionneLesQuantitesDUnLotDeMemeDate() throws Exception {
        var riz = idDe("Riz blanc cru");
        ajouter(riz, "500", DANS_UN_MOIS).andExpect(status().isCreated());

        ajouter(riz, "1000", DANS_UN_MOIS)
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.quantiteDisponible").value(1500));
    }

    @Test
    void creeUnAutreLotPourUneAutreDate() throws Exception {
        var riz = idDe("Riz blanc cru");
        var premier = idProduit(ajouter(riz, "500", DANS_UN_MOIS).andExpect(status().isCreated()));

        var second = idProduit(ajouter(riz, "1000", DANS_UN_MOIS.plusDays(10)).andExpect(status().isCreated()));

        assertThat(second).isNotEqualTo(premier);
    }

    @Test
    void accepteUnProduitQuiPerimeAujourdHui() throws Exception {
        ajouter(idDe("Riz blanc cru"), "500", LocalDate.now()).andExpect(status().isCreated());
    }

    @Test
    void refuseUneDatePasseeOuUneQuantiteNonPositive() throws Exception {
        ajouter(idDe("Riz blanc cru"), "0", LocalDate.now().minusDays(1))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.champs.length()").value(2))
                .andExpect(jsonPath("$.champs[?(@.champ == 'datePeremption')].message")
                        .value("ne doit pas être une date passée"))
                .andExpect(jsonPath("$.champs[?(@.champ == 'quantite')]").exists());
    }

    @Test
    void refuseUnIngredientInexistant() throws Exception {
        ajouter(999999L, "500", DANS_UN_MOIS)
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Ingrédient introuvable : 999999"));
    }

    @Test
    void renvoieUne404PourUnProduitInexistant() throws Exception {
        mockMvc.perform(get("/api/armoire/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message").value("Produit introuvable dans l'armoire : 999999"));
    }

    @Test
    void empecheDeSupprimerUnIngredientAuPlacard() throws Exception {
        var riz = idDe("Riz blanc cru");
        ajouter(riz, "500", DANS_UN_MOIS).andExpect(status().isCreated());

        mockMvc.perform(delete("/api/ingredients/{id}", riz))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.message")
                        .value("Impossible de supprimer « Riz blanc cru » : il est utilisé au placard"));
    }

    private ResultActions ajouter(long ingredientId, String quantite, LocalDate datePeremption) throws Exception {
        var json = """
                {"ingredientId": %d, "quantite": %s, "datePeremption": "%s"}
                """.formatted(ingredientId, quantite, datePeremption);
        return mockMvc.perform(
                post("/api/armoire").contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long idProduit(ResultActions resultat) throws Exception {
        return JsonMapper.builder()
                .build()
                .readTree(resultat.andReturn().getResponse().getContentAsString())
                .get("id")
                .asLong();
    }

    private long idDe(String nom) throws Exception {
        var json = mockMvc.perform(get("/api/ingredients").param("nom", nom))
                .andReturn()
                .getResponse()
                .getContentAsString();
        return JsonMapper.builder().build().readTree(json).get(0).get("id").asLong();
    }
}
