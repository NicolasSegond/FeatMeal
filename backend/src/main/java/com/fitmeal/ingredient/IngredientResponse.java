package com.fitmeal.ingredient;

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
        SourceIngredient source) {

    static IngredientResponse from(Ingredient ingredient) {
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getNom(),
                ingredient.getCalories100g(),
                ingredient.getProteines100g(),
                ingredient.getGlucides100g(),
                ingredient.getLipides100g(),
                ingredient.getRayon(),
                ingredient.getUniteMesure(),
                ingredient.getCodeBarres(),
                ingredient.getPoidsUnitaireG(),
                ingredient.getConditionnement(),
                ingredient.getSource());
    }
}
