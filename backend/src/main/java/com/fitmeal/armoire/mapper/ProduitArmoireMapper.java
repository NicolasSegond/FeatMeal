package com.fitmeal.armoire.mapper;

import com.fitmeal.armoire.dto.ProduitArmoireResponse;
import com.fitmeal.armoire.entity.ProduitArmoire;
import com.fitmeal.ingredient.dto.IngredientResponse;

public final class ProduitArmoireMapper {

    private ProduitArmoireMapper() {}

    public static ProduitArmoireResponse toResponse(ProduitArmoire produit, IngredientResponse ingredient) {
        return new ProduitArmoireResponse(
                produit.getId(),
                produit.getIngredientId(),
                ingredient.nom(),
                produit.getQuantiteDisponible(),
                ingredient.uniteMesure(),
                produit.getDatePeremption());
    }
}
