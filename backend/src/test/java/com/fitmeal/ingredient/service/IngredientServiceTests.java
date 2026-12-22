package com.fitmeal.ingredient.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitmeal.ingredient.dto.CreerIngredientRequest;
import com.fitmeal.ingredient.dto.ModifierIngredientRequest;
import com.fitmeal.ingredient.entity.Ingredient;
import com.fitmeal.ingredient.entity.RayonEnum;
import com.fitmeal.ingredient.entity.SourceIngredientEnum;
import com.fitmeal.ingredient.entity.UniteMesureEnum;
import com.fitmeal.ingredient.entity.ValeursNutritionnelles;
import com.fitmeal.ingredient.exception.IngredientEnDoubleException;
import com.fitmeal.ingredient.exception.IngredientIntrouvableException;
import com.fitmeal.ingredient.exception.IngredientUtiliseException;
import com.fitmeal.ingredient.repository.IngredientRepository;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Limit;

@ExtendWith(MockitoExtension.class)
class IngredientServiceTests {

    @Mock
    private IngredientRepository ingredientRepository;

    @Mock
    private VerificateurUtilisationIngredient armoire;

    @Mock
    private VerificateurUtilisationIngredient recettes;

    private IngredientService ingredientService;

    @BeforeEach
    void creerLeService() {
        ingredientService = new IngredientService(ingredientRepository, List.of(armoire, recettes));
    }

    @Test
    void rechercheSansLesEspacesAutourDuTexte() {
        var riz = Ingredient.creerManuel(
                "Riz blanc cru",
                new ValeursNutritionnelles(360, 7, 79, 1),
                RayonEnum.EPICERIE,
                UniteMesureEnum.GRAMME,
                null,
                null,
                null);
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
                .isInstanceOf(IngredientIntrouvableException.class)
                .hasMessageContaining("42");
    }

    @Test
    void creeUnIngredientManuelAuNomNettoye() {
        when(ingredientRepository.save(any(Ingredient.class))).thenAnswer(appel -> appel.getArgument(0));

        var cree = ingredientService.creer(requete("  Quinoa  ", null));

        var captor = ArgumentCaptor.forClass(Ingredient.class);
        verify(ingredientRepository).save(captor.capture());
        assertThat(captor.getValue().getNom()).isEqualTo("Quinoa");
        assertThat(captor.getValue().getSource()).isEqualTo(SourceIngredientEnum.MANUEL);
        assertThat(cree.calories100g()).isEqualTo(368);
    }

    @Test
    void refuseUnNomDejaUtilise() {
        when(ingredientRepository.existsByNomIgnoreCase("Quinoa")).thenReturn(true);

        assertThatThrownBy(() -> ingredientService.creer(requete("Quinoa", null)))
                .isInstanceOf(IngredientEnDoubleException.class)
                .hasMessageContaining("nom");
        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void refuseUnCodeBarresDejaUtilise() {
        when(ingredientRepository.existsByCodeBarres("3017620422003")).thenReturn(true);

        assertThatThrownBy(() -> ingredientService.creer(requete("Quinoa", "3017620422003")))
                .isInstanceOf(IngredientEnDoubleException.class)
                .hasMessageContaining("code-barres");
        verify(ingredientRepository, never()).save(any());
    }

    @Test
    void modifieUnIngredientExistant() {
        var quinoa = quinoa();
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(quinoa));

        var modifie = ingredientService.modifier(7L, modification("  Quinoa cuit ", null));

        assertThat(modifie.nom()).isEqualTo("Quinoa cuit");
        assertThat(modifie.calories100g()).isEqualTo(120);
        assertThat(quinoa.getNom()).isEqualTo("Quinoa cuit");
    }

    @Test
    void refuseDeModifierUnIngredientInexistant() {
        when(ingredientRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ingredientService.modifier(42L, modification("Quinoa", null)))
                .isInstanceOf(IngredientIntrouvableException.class);
    }

    @Test
    void refuseLeNomDUnAutreIngredientSansToucherALEntite() {
        var quinoa = quinoa();
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(quinoa));
        when(ingredientRepository.existsByNomIgnoreCaseAndIdNot("Riz blanc cru", 7L))
                .thenReturn(true);

        assertThatThrownBy(() -> ingredientService.modifier(7L, modification("Riz blanc cru", null)))
                .isInstanceOf(IngredientEnDoubleException.class)
                .hasMessageContaining("nom");
        assertThat(quinoa.getNom()).isEqualTo("Quinoa");
    }

    @Test
    void refuseLeCodeBarresDUnAutreIngredient() {
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(quinoa()));
        when(ingredientRepository.existsByCodeBarresAndIdNot("3017620422003", 7L))
                .thenReturn(true);

        assertThatThrownBy(() -> ingredientService.modifier(7L, modification("Quinoa", "3017620422003")))
                .isInstanceOf(IngredientEnDoubleException.class)
                .hasMessageContaining("code-barres");
    }

    @Test
    void supprimeUnIngredientInutilise() {
        var quinoa = quinoa();
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(quinoa));
        when(armoire.utilisation(7L)).thenReturn(Optional.empty());
        when(recettes.utilisation(7L)).thenReturn(Optional.empty());

        ingredientService.supprimer(7L);

        verify(ingredientRepository).delete(quinoa);
    }

    @Test
    void refuseDeSupprimerUnIngredientUtiliseEnExpliquantOu() {
        when(ingredientRepository.findById(7L)).thenReturn(Optional.of(quinoa()));
        when(armoire.utilisation(7L)).thenReturn(Optional.of("au placard"));
        when(recettes.utilisation(7L)).thenReturn(Optional.of("dans 2 recettes"));

        assertThatThrownBy(() -> ingredientService.supprimer(7L))
                .isInstanceOf(IngredientUtiliseException.class)
                .hasMessage("Impossible de supprimer « Quinoa » : il est utilisé au placard et dans 2 recettes");
        verify(ingredientRepository, never()).delete(any());
    }

    @Test
    void refuseDeSupprimerUnIngredientInexistant() {
        when(ingredientRepository.findById(42L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> ingredientService.supprimer(42L)).isInstanceOf(IngredientIntrouvableException.class);
        verify(ingredientRepository, never()).delete(any());
    }

    private static Ingredient quinoa() {
        return Ingredient.creerManuel(
                "Quinoa",
                new ValeursNutritionnelles(368, 14, 64, 6),
                RayonEnum.EPICERIE,
                UniteMesureEnum.GRAMME,
                null,
                null,
                500.0);
    }

    private static ModifierIngredientRequest modification(String nom, String codeBarres) {
        return new ModifierIngredientRequest(
                nom, 120.0, 4.4, 21.0, 1.9, RayonEnum.EPICERIE, UniteMesureEnum.GRAMME, codeBarres, null, 500.0);
    }

    private static CreerIngredientRequest requete(String nom, String codeBarres) {
        return new CreerIngredientRequest(
                nom, 368.0, 14.0, 64.0, 6.0, RayonEnum.EPICERIE, UniteMesureEnum.GRAMME, codeBarres, null, 500.0);
    }
}
