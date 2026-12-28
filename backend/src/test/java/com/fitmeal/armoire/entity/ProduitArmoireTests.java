package com.fitmeal.armoire.entity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class ProduitArmoireTests {

    private static final LocalDate DATE = LocalDate.of(2027, 3, 10);

    @Test
    void creeUnLot() {
        var produit = ProduitArmoire.creer(1L, 8L, 500, DATE);

        assertThat(produit.getUserId()).isEqualTo(1L);
        assertThat(produit.getIngredientId()).isEqualTo(8L);
        assertThat(produit.getQuantiteDisponible()).isEqualTo(500);
        assertThat(produit.getDatePeremption()).isEqualTo(DATE);
    }

    @Test
    void ajouteLaQuantiteAuLot() {
        var produit = ProduitArmoire.creer(1L, 8L, 500, DATE);

        produit.ajouter(1000);

        assertThat(produit.getQuantiteDisponible()).isEqualTo(1500);
    }

    @Test
    void refuseUneQuantiteNulleOuNegative() {
        assertThatThrownBy(() -> ProduitArmoire.creer(1L, 8L, 0, DATE)).isInstanceOf(IllegalArgumentException.class);
        var produit = ProduitArmoire.creer(1L, 8L, 500, DATE);
        assertThatThrownBy(() -> produit.ajouter(-1)).isInstanceOf(IllegalArgumentException.class);
    }
}
