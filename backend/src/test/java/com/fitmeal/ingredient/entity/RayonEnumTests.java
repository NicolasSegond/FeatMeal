package com.fitmeal.ingredient.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class RayonEnumTests {

    @ParameterizedTest
    @CsvSource({
        "0201, FRUITS_LEGUMES", // légumes : rayon du groupe
        "0203, EPICERIE", // légumineuses : le sous-groupe l'emporte sur le groupe
        "0402, VIANDES_POISSONS",
        "0410, FRAIS", // œufs
        "0503, FRAIS",
        "0603, BOISSONS",
        "0801, SURGELES",
        "0901, FRAIS", // beurres
        "0902, EPICERIE", // huiles
        "9901, AUTRE" // groupe inconnu
    })
    void deduitLeRayonDuGroupeCiqual(String codeSousGroupe, RayonEnum attendu) {
        assertThat(RayonEnum.depuisSousGroupeCiqual(codeSousGroupe)).isEqualTo(attendu);
    }
}
