package com.fitmeal.ingredient.dto;

import com.fitmeal.ingredient.entity.RayonEnum;
import com.fitmeal.ingredient.entity.UniteMesureEnum;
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
public record CreerIngredientRequest(
        @NotBlank @Size(max = 255) String nom,
        @NotNull @PositiveOrZero Double calories100g,
        @NotNull @PositiveOrZero Double proteines100g,
        @NotNull @PositiveOrZero Double glucides100g,
        @NotNull @PositiveOrZero Double lipides100g,
        @NotNull RayonEnum rayon,
        @NotNull UniteMesureEnum uniteMesure,

        @Pattern(regexp = "\\d{8,14}", message = "doit contenir de 8 à 14 chiffres")
        String codeBarres,

        @Positive Double poidsUnitaireG,
        @Positive Double conditionnement) {}
