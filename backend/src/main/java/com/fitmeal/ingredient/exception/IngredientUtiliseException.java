package com.fitmeal.ingredient.exception;

import com.fitmeal.common.error.ConflictException;
import java.util.List;

/** Un ingrédient encore utilisé (placard, recette…) ne peut pas être supprimé (US-02.3). */
public class IngredientUtiliseException extends ConflictException {

    public IngredientUtiliseException(String nom, List<String> utilisations) {
        super("Impossible de supprimer « " + nom + " » : il est utilisé " + String.join(" et ", utilisations));
    }
}
