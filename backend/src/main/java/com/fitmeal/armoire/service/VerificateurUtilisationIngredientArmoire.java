package com.fitmeal.armoire.service;

import com.fitmeal.armoire.repository.ProduitArmoireRepository;
import com.fitmeal.ingredient.service.VerificateurUtilisationIngredient;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Empêche de supprimer un ingrédient présent dans l'armoire d'un utilisateur (US-02.3). */
@Component
@RequiredArgsConstructor
class VerificateurUtilisationIngredientArmoire implements VerificateurUtilisationIngredient {

    private final ProduitArmoireRepository produitArmoireRepository;

    @Override
    public Optional<String> utilisation(Long ingredientId) {
        return produitArmoireRepository.existsByIngredientId(ingredientId)
                ? Optional.of("au placard")
                : Optional.empty();
    }
}
