package com.fitmeal.ingredient.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class IngredientTests {

    private static final ValeursNutritionnelles QUINOA = new ValeursNutritionnelles(368, 14, 64, 6);

    @Test
    void unIngredientSaisiALaMainEstToujoursManuel() {
        var ingredient = Ingredient.creerManuel(
                "Quinoa", QUINOA, Rayon.EPICERIE, UniteMesure.GRAMME, "3017620422003", null, 500.0);

        assertThat(ingredient.getSource()).isEqualTo(SourceIngredient.MANUEL);
        assertThat(ingredient.getValeursNutritionnelles()).isEqualTo(QUINOA);
        assertThat(ingredient.getCodeBarres()).isEqualTo("3017620422003");
        assertThat(ingredient.getConditionnement()).isEqualTo(500.0);
    }

    @Test
    void retireLesEspacesAutourDuNom() {
        var ingredient =
                Ingredient.creerManuel("  Quinoa ", QUINOA, Rayon.EPICERIE, UniteMesure.GRAMME, null, null, null);

        assertThat(ingredient.getNom()).isEqualTo("Quinoa");
    }
}
