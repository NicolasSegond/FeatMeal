package com.fitmeal.ingredient.client;

/**
 * Ligne de la table Ciqual. Une teneur vaut {@code null} quand Ciqual ne la connaît pas (« - »).
 *
 * @param codeSousGroupe code à 4 chiffres, dont les 2 premiers sont le code du groupe
 */
public record AlimentCiqual(
        Integer code,
        String nom,
        String codeSousGroupe,
        Double calories100g,
        Double proteines100g,
        Double glucides100g,
        Double lipides100g) {

    /** Seuls les aliments dont les quatre teneurs sont connues sont utiles au calcul des macros. */
    public boolean aSesValeursNutritionnelles() {
        return calories100g != null && proteines100g != null && glucides100g != null && lipides100g != null;
    }
}
