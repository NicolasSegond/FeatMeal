package com.fitmeal.armoire.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fitmeal.armoire.dto.AjouterProduitArmoireRequest;
import com.fitmeal.armoire.entity.ProduitArmoire;
import com.fitmeal.armoire.exception.ProduitArmoireIntrouvableException;
import com.fitmeal.armoire.repository.ProduitArmoireRepository;
import com.fitmeal.ingredient.dto.IngredientResponse;
import com.fitmeal.ingredient.entity.RayonEnum;
import com.fitmeal.ingredient.entity.SourceIngredientEnum;
import com.fitmeal.ingredient.entity.UniteMesureEnum;
import com.fitmeal.ingredient.exception.IngredientIntrouvableException;
import com.fitmeal.ingredient.service.IngredientService;
import com.fitmeal.user.service.CurrentUserService;
import java.time.LocalDate;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ArmoireServiceTests {

    private static final long UTILISATEUR = 1L;

    private static final long RIZ = 8L;

    private static final LocalDate DATE = LocalDate.of(2027, 3, 10);

    @Mock
    private ProduitArmoireRepository produitArmoireRepository;

    @Mock
    private IngredientService ingredientService;

    @Mock
    private CurrentUserService currentUserService;

    @InjectMocks
    private ArmoireService armoireService;

    @Test
    void creeUneLignePourUnNouveauLot() {
        when(ingredientService.trouver(RIZ)).thenReturn(riz());
        when(currentUserService.getCurrentUserId()).thenReturn(UTILISATEUR);
        when(produitArmoireRepository.findByUserIdAndIngredientIdAndDatePeremption(UTILISATEUR, RIZ, DATE))
                .thenReturn(Optional.empty());
        when(produitArmoireRepository.save(any(ProduitArmoire.class))).thenAnswer(appel -> appel.getArgument(0));

        var ajout = armoireService.ajouter(new AjouterProduitArmoireRequest(RIZ, 500.0, DATE));

        assertThat(ajout.nouvelleLigne()).isTrue();
        assertThat(ajout.produit().nomIngredient()).isEqualTo("Riz blanc cru");
        assertThat(ajout.produit().quantiteDisponible()).isEqualTo(500);
        assertThat(ajout.produit().uniteMesure()).isEqualTo(UniteMesureEnum.GRAMME);
    }

    @Test
    void ajouteLaQuantiteAuLotDeMemeDate() {
        var lot = ProduitArmoire.creer(UTILISATEUR, RIZ, 500, DATE);
        when(ingredientService.trouver(RIZ)).thenReturn(riz());
        when(currentUserService.getCurrentUserId()).thenReturn(UTILISATEUR);
        when(produitArmoireRepository.findByUserIdAndIngredientIdAndDatePeremption(UTILISATEUR, RIZ, DATE))
                .thenReturn(Optional.of(lot));

        var ajout = armoireService.ajouter(new AjouterProduitArmoireRequest(RIZ, 1000.0, DATE));

        assertThat(ajout.nouvelleLigne()).isFalse();
        assertThat(ajout.produit().quantiteDisponible()).isEqualTo(1500);
        verify(produitArmoireRepository, never()).save(any());
    }

    @Test
    void refuseUnIngredientInexistant() {
        when(ingredientService.trouver(42L)).thenThrow(new IngredientIntrouvableException(42L));

        assertThatThrownBy(() -> armoireService.ajouter(new AjouterProduitArmoireRequest(42L, 500.0, DATE)))
                .isInstanceOf(IngredientIntrouvableException.class);
        verify(produitArmoireRepository, never()).save(any());
    }

    @Test
    void neTrouvePasLeProduitDUnAutreUtilisateur() {
        when(currentUserService.getCurrentUserId()).thenReturn(UTILISATEUR);
        when(produitArmoireRepository.findByIdAndUserId(5L, UTILISATEUR)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> armoireService.trouver(5L))
                .isInstanceOf(ProduitArmoireIntrouvableException.class)
                .hasMessage("Produit introuvable dans l'armoire : 5");
    }

    private static IngredientResponse riz() {
        return new IngredientResponse(
                RIZ,
                "Riz blanc cru",
                360,
                7,
                79,
                1,
                RayonEnum.EPICERIE,
                UniteMesureEnum.GRAMME,
                null,
                null,
                1000.0,
                SourceIngredientEnum.MANUEL);
    }
}
