package com.fitmeal.ingredient;

import com.fitmeal.IntegrationTest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@IntegrationTest
class IngredientIntegrationTests {

	@Autowired
	private MockMvc mockMvc;

	@ParameterizedTest
	@CsvSource({ "poulet, Blanc de poulet", "POULET, Blanc de poulet", "pates, Pâtes crues", "Pâtes, Pâtes crues",
			"boeuf, Bœuf haché 5 %" })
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

}
