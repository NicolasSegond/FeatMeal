package com.fitmeal.ingredient.exception;

import com.fitmeal.common.error.ResourceNotFoundException;

public class IngredientIntrouvableException extends ResourceNotFoundException {

    public IngredientIntrouvableException(Long id) {
        super("Ingrédient introuvable : " + id);
    }
}
