package com.fitmeal.ingredient.entity;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class UniteMesureEnumTests {

    @ParameterizedTest
    @CsvSource({"0602, MILLILITRE", "0501, MILLILITRE", "0502, GRAMME", "0301, GRAMME"})
    void mesureLesBoissonsEtLesLaitsEnMillilitres(String codeSousGroupe, UniteMesureEnum attendue) {
        assertThat(UniteMesureEnum.depuisSousGroupeCiqual(codeSousGroupe)).isEqualTo(attendue);
    }
}
