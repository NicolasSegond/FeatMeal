package com.fitmeal.ingredient;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

/**
 * Données d'un ingrédient saisies par l'utilisateur. Les valeurs nutritionnelles sont des {@code Double} et non des
 * {@code double} : un champ absent du JSON vaut alors {@code null} et {@code @NotNull} le signale, au lieu de valoir 0.
 */
public record IngredientRequest(
        @NotBlank @Size(max = 255) String nom,
        @NotNull @PositiveOrZero Double calories100g,
        @NotNull @PositiveOrZero Double proteines100g,
        @NotNull @PositiveOrZero Double glucides100g,
        @NotNull @PositiveOrZero Double lipides100g,
        @NotNull Rayon rayon,
        @NotNull UniteMesure uniteMesure,

        @Pattern(regexp = "\\d{8,14}", message = "doit contenir de 8 à 14 chiffres")
        String codeBarres,

        @Positive Double poidsUnitaireG,
        @Positive Double conditionnement) {

    /** Nouvel ingrédient saisi à la main : la source est toujours MANUEL, quoi qu'envoie le client. */
    Ingredient toNewEntity() {
        var ingredient = new Ingredient();
        ingredient.setNom(nom.strip());
        ingredient.setCalories100g(calories100g);
        ingredient.setProteines100g(proteines100g);
        ingredient.setGlucides100g(glucides100g);
        ingredient.setLipides100g(lipides100g);
        ingredient.setRayon(rayon);
        ingredient.setUniteMesure(uniteMesure);
        ingredient.setCodeBarres(codeBarres);
        ingredient.setPoidsUnitaireG(poidsUnitaireG);
        ingredient.setConditionnement(conditionnement);
        ingredient.setSource(SourceIngredient.MANUEL);
        return ingredient;
    }
}
