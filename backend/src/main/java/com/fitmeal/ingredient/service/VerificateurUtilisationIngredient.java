package com.fitmeal.ingredient.service;

import java.util.Optional;

/**
 * Implémenté par chaque domaine qui référence un ingrédient (armoire, recettes…), pour empêcher la suppression d'un
 * ingrédient encore utilisé (US-02.3). Le domaine ingredient ne dépend ainsi d'aucun de ces domaines.
 */
public interface VerificateurUtilisationIngredient {

    /**
     * @return où l'ingrédient est utilisé, pour compléter « il est utilisé … » (ex. « au placard », « dans 2 recettes
     *     »), ou vide s'il ne l'est pas dans ce domaine
     */
    Optional<String> utilisation(Long ingredientId);
}
