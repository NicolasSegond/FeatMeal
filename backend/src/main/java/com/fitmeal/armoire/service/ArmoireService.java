package com.fitmeal.armoire.service;

import com.fitmeal.armoire.dto.AjoutProduitArmoire;
import com.fitmeal.armoire.dto.AjouterProduitArmoireRequest;
import com.fitmeal.armoire.dto.ProduitArmoireResponse;
import com.fitmeal.armoire.entity.ProduitArmoire;
import com.fitmeal.armoire.exception.ProduitArmoireIntrouvableException;
import com.fitmeal.armoire.mapper.ProduitArmoireMapper;
import com.fitmeal.armoire.repository.ProduitArmoireRepository;
import com.fitmeal.ingredient.service.IngredientService;
import com.fitmeal.user.service.CurrentUserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ArmoireService {

    private final ProduitArmoireRepository produitArmoireRepository;

    private final IngredientService ingredientService;

    private final CurrentUserService currentUserService;

    /** Ajoute un lot à l'armoire de l'utilisateur, ou augmente le lot du même ingrédient à la même date (US-03.1). */
    @Transactional
    public AjoutProduitArmoire ajouter(AjouterProduitArmoireRequest requete) {
        var ingredient = ingredientService.trouver(requete.ingredientId());
        var userId = currentUserService.getCurrentUserId();
        var lotExistant = produitArmoireRepository.findByUserIdAndIngredientIdAndDatePeremption(
                userId, requete.ingredientId(), requete.datePeremption());

        lotExistant.ifPresent(lot -> lot.ajouter(requete.quantite()));
        var produit = lotExistant.orElseGet(() -> produitArmoireRepository.save(
                ProduitArmoire.creer(userId, requete.ingredientId(), requete.quantite(), requete.datePeremption())));
        return new AjoutProduitArmoire(ProduitArmoireMapper.toResponse(produit, ingredient), lotExistant.isEmpty());
    }

    public ProduitArmoireResponse trouver(Long id) {
        var produit = produitArmoireRepository
                .findByIdAndUserId(id, currentUserService.getCurrentUserId())
                .orElseThrow(() -> new ProduitArmoireIntrouvableException(id));
        return ProduitArmoireMapper.toResponse(produit, ingredientService.trouver(produit.getIngredientId()));
    }
}
