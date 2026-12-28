package com.fitmeal.ingredient.client;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.core.io.ClassPathResource;

class CiqualClientTests {

    @ParameterizedTest
    @CsvSource(
            delimiter = '|',
            value = {"18,3|18.3", "274|274.0", "0|0.0", "traces|0.0", "< 0,5|0.0", "' 2,86 '|2.86"})
    void litLesTeneursCiqual(String teneur, double attendue) {
        assertThat(CiqualClient.lireTeneur(teneur)).isEqualTo(attendue);
    }

    @Test
    void uneTeneurInconnueVautNull() {
        assertThat(CiqualClient.lireTeneur("-")).isNull();
    }

    @Test
    void litChaqueLigneDuFichier() {
        var aliments = client("ciqual/ciqual-test.csv").lireAliments();

        assertThat(aliments).hasSize(5);
        assertThat(aliments.get(1))
                .isEqualTo(new AlimentCiqual(5010, "Bière \"spéciale\" (5-6° alcool)", "0603", 45.0, 0.48, 4.55, 0.0));
        assertThat(aliments.get(3).aSesValeursNutritionnelles()).isFalse();
    }

    @Test
    void litLaTableCiqualLivreeAvecLApplication() {
        var aliments = client("ciqual/ciqual.csv").lireAliments();

        assertThat(aliments).hasSize(3185);
        assertThat(aliments)
                .filteredOn(AlimentCiqual::aSesValeursNutritionnelles)
                .hasSize(2298);
    }

    private static CiqualClient client(String fichier) {
        return new CiqualClient(new CiqualProperties(new ClassPathResource(fichier), false));
    }
}
