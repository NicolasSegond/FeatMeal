package com.fitmeal.ingredient.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IngredientTests {

    private static final ValeursNutritionnelles QUINOA = new ValeursNutritionnelles(368, 14, 64, 6);

    @Test
    void unIngredientSaisiALaMainEstToujoursManuel() {
        var ingredient = Ingredient.creerManuel(
                "Quinoa", QUINOA, RayonEnum.EPICERIE, UniteMesureEnum.GRAMME, "3017620422003", null, 500.0);

        assertThat(ingredient.getSource()).isEqualTo(SourceIngredientEnum.MANUEL);
        assertThat(ingredient.getValeursNutritionnelles()).isEqualTo(QUINOA);
        assertThat(ingredient.getCodeBarres()).isEqualTo("3017620422003");
        assertThat(ingredient.getConditionnement()).isEqualTo(500.0);
    }

    @Test
    void retireLesEspacesAutourDuNom() {
        var ingredient = Ingredient.creerManuel(
                "  Quinoa ", QUINOA, RayonEnum.EPICERIE, UniteMesureEnum.GRAMME, null, null, null);

        assertThat(ingredient.getNom()).isEqualTo("Quinoa");
    }
}
