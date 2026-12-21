package com.fitmeal.ingredient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitmeal.common.error.ConflictException;
import com.fitmeal.common.error.ResourceNotFoundException;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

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

    @Test
    void creeUnIngredientManuelAuNomNettoye() {
        when(ingredientRepository.save(any(Ingredient.class))).thenAnswer(appel -> appel.getArgument(0));

        var cree = ingredientService.creer(requete("  Quinoa  ", null));

        var captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Quinoa");
        assertThat(captor.getValue().getSource()).isEqualTo(SourceIngredient.MANUEL);
        assertThat(cree.calories100g()).isEqualTo(368);
    }

    @Test
    void refuseUnNomDejaUtilise() {
        when(ingredientRepository.existsByNomIgnoreCase("Quinoa")).thenReturn(true);

        assertThatThrownBy(() -> ingredientService.creer(requete("Quinoa", null)))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("nom");
        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void refuseUnCodeBarresDejaUtilise() {
        when(ingredientRepository.existsByCodeBarres("3017620422003")).thenReturn(true);

        assertThatThrownBy(() -> ingredientService.creer(requete("Quinoa", "3017620422003")))
                .isInstanceOf(ConflictException.class)
                .hasMessageContaining("code-barres");
        verify(ingredientRepository, never()).save(any());
    }

    private static IngredientRequest requete(String nom, String codeBarres) {
        return new IngredientRequest(
                nom, 368.0, 14.0, 64.0, 6.0, Rayon.EPICERIE, UniteMesure.GRAMME, codeBarres, null, 500.0);
    }
}
