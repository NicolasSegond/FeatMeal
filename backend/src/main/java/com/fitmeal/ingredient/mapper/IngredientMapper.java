package com.fitmeal.ingredient.mapper;

import com.fitmeal.ingredient.dto.CreerIngredientRequest;
import com.fitmeal.ingredient.dto.IngredientResponse;
import com.fitmeal.ingredient.dto.ModifierIngredientRequest;
import com.fitmeal.ingredient.entity.Ingredient;
import com.fitmeal.ingredient.entity.ValeursNutritionnelles;

/** Conversions entre l'entité {@link Ingredient} et les DTO de l'API. */
public final class IngredientMapper {

    private IngredientMapper() {}

    public static Ingredient toNouvelIngredient(CreerIngredientRequest requete) {
        var valeurs = new ValeursNutritionnelles(
                requete.calories100g(), requete.proteines100g(), requete.glucides100g(), requete.lipides100g());
        return Ingredient.creerManuel(
                requete.nom(),
                valeurs,
                requete.rayon(),
                requete.uniteMesure(),
                requete.codeBarres(),
                requete.poidsUnitaireG(),
                requete.conditionnement());
    }

    public static void appliquerModification(ModifierIngredientRequest requete, Ingredient ingredient) {
        var valeurs = new ValeursNutritionnelles(
                requete.calories100g(), requete.proteines100g(), requete.glucides100g(), requete.lipides100g());
        ingredient.modifier(
                requete.nom(),
                valeurs,
                requete.rayon(),
                requete.uniteMesure(),
                requete.codeBarres(),
                requete.poidsUnitaireG(),
                requete.conditionnement());
    }

    public static IngredientResponse toResponse(Ingredient ingredient) {
        var valeurs = ingredient.getValeursNutritionnelles();
        return new IngredientResponse(
                ingredient.getId(),
                ingredient.getNom(),
                valeurs.calories100g(),
                valeurs.proteines100g(),
                valeurs.glucides100g(),
                valeurs.lipides100g(),
                ingredient.getRayon(),
                ingredient.getUniteMesure(),
                ingredient.getCodeBarres(),
                ingredient.getPoidsUnitaireG(),
                ingredient.getConditionnement(),
                ingredient.getSource());
    }
}
