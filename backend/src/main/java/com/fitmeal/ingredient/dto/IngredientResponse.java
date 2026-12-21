package com.fitmeal.ingredient.dto;

import com.fitmeal.ingredient.entity.RayonEnum;
import com.fitmeal.ingredient.entity.SourceIngredientEnum;
import com.fitmeal.ingredient.entity.UniteMesureEnum;

public record IngredientResponse(
        Long id,
        String nom,
        double calories100g,
        double proteines100g,
        double glucides100g,
        double lipides100g,
        RayonEnum rayon,
        UniteMesureEnum uniteMesure,
        String codeBarres,
        Double poidsUnitaireG,
        Double conditionnement,
        SourceIngredientEnum source) {}
