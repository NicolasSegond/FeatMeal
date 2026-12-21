package com.fitmeal.ingredient.dto;

import com.fitmeal.ingredient.entity.Rayon;
import com.fitmeal.ingredient.entity.SourceIngredient;
import com.fitmeal.ingredient.entity.UniteMesure;

public record IngredientResponse(
        Long id,
        String nom,
        double calories100g,
        double proteines100g,
        double glucides100g,
        double lipides100g,
        Rayon rayon,
        UniteMesure uniteMesure,
        String codeBarres,
        Double poidsUnitaireG,
        Double conditionnement,
        SourceIngredient source) {}
