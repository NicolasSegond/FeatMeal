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

    @Test
    void modifieToutSaufLaSource() {
        var ingredient = Ingredient.creerManuel(
                "Quinoa", QUINOA, RayonEnum.EPICERIE, UniteMesureEnum.GRAMME, "3017620422003", null, 500.0);
        var corrigees = new ValeursNutritionnelles(120, 4.4, 21, 1.9);

        ingredient.modifier(" Quinoa cuit ", corrigees, RayonEnum.FRAIS, UniteMesureEnum.PIECE, null, 150.0, null);

        assertThat(ingredient.getNom()).isEqualTo("Quinoa cuit");
        assertThat(ingredient.getValeursNutritionnelles()).isEqualTo(corrigees);
        assertThat(ingredient.getRayon()).isEqualTo(RayonEnum.FRAIS);
        assertThat(ingredient.getUniteMesure()).isEqualTo(UniteMesureEnum.PIECE);
        assertThat(ingredient.getCodeBarres()).isNull();
        assertThat(ingredient.getPoidsUnitaireG()).isEqualTo(150.0);
        assertThat(ingredient.getConditionnement()).isNull();
        assertThat(ingredient.getSource()).isEqualTo(SourceIngredientEnum.MANUEL);
    }

    @Test
    void unAlimentCiqualGardeSonCodeEtSaSource() {
        var ingredient = Ingredient.creerDepuisCiqual(
                4008, "Pomme de terre, sans peau, crue", QUINOA, RayonEnum.FRUITS_LEGUMES, UniteMesureEnum.GRAMME);

        assertThat(ingredient.getSource()).isEqualTo(SourceIngredientEnum.CIQUAL);
        assertThat(ingredient.getCodeCiqual()).isEqualTo(4008);
        assertThat(ingredient.getCodeBarres()).isNull();
        assertThat(ingredient.getConditionnement()).isNull();
    }
}
