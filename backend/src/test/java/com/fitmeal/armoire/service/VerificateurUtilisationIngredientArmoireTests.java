package com.fitmeal.armoire.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.fitmeal.armoire.repository.ProduitArmoireRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class VerificateurUtilisationIngredientArmoireTests {

    @Mock
    private ProduitArmoireRepository produitArmoireRepository;

    @InjectMocks
    private VerificateurUtilisationIngredientArmoire verificateur;

    @Test
    void signaleUnIngredientAuPlacard() {
        when(produitArmoireRepository.existsByIngredientId(8L)).thenReturn(true);

        assertThat(verificateur.utilisation(8L)).contains("au placard");
    }

    @Test
    void neSignaleRienPourUnIngredientAbsentDeLArmoire() {
        when(produitArmoireRepository.existsByIngredientId(8L)).thenReturn(false);

        assertThat(verificateur.utilisation(8L)).isEmpty();
    }
}
