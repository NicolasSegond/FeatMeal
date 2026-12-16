package com.fitmeal.ingredient;

import java.util.List;
import java.util.Optional;

import com.fitmeal.common.error.ResourceNotFoundException;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTests {

	@Mock
	private IngredientRepository ingredientRepository;

	@InjectMocks
	private IngredientService ingredientService;

	@Test
	void rechercheSansLesEspacesAutourDuTexte() {
		var riz = new Ingredient();
		riz.setNom("Riz blanc cru");
		riz.setCalories100g(360);
		when(ingredientRepository.rechercherParNom("riz", Limit.of(IngredientService.NB_MAX_RESULTATS)))
				.thenReturn(List.of(riz));

		var resultats = ingredientService.rechercher("  riz ");

		assertThat(resultats).singleElement().satisfies(resultat -> {
			assertThat(resultat.nom()).isEqualTo("Riz blanc cru");
			assertThat(resultat.calories100g()).isEqualTo(360);
		});
	}

	@Test
	void signaleUnIngredientInexistant() {
		when(ingredientRepository.findById(42L)).thenReturn(Optional.empty());

		assertThatThrownBy(() -> ingredientService.trouver(42L))
				.isInstanceOf(ResourceNotFoundException.class)
				.hasMessageContaining("42");
	}

}
