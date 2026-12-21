package com.fitmeal.ingredient.exception;

import com.fitmeal.common.error.ConflictException;

/** Un ingrédient porte déjà ce nom (sans tenir compte de la casse) ou ce code-barres. */
public final class IngredientEnDoubleException extends ConflictException {

    private IngredientEnDoubleException(String message) {
        super(message);
    }

    public static IngredientEnDoubleException parNom(String nom) {
        return new IngredientEnDoubleException("Un ingrédient porte déjà ce nom : " + nom);
    }

    public static IngredientEnDoubleException parCodeBarres(String codeBarres) {
        return new IngredientEnDoubleException("Un ingrédient porte déjà ce code-barres : " + codeBarres);
    }
}
