package com.fitmeal.armoire.dto;

import com.fitmeal.ingredient.entity.UniteMesureEnum;
import java.time.LocalDate;

public record ProduitArmoireResponse(
        Long id,
        Long ingredientId,
        String nomIngredient,
        double quantiteDisponible,
        UniteMesureEnum uniteMesure,
        LocalDate datePeremption) {}
