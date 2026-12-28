package com.fitmeal.ingredient.entity;

public enum UniteMesureEnum {
    GRAMME,
    MILLILITRE,
    PIECE;

    private static final String GROUPE_CIQUAL_BOISSONS = "06";

    private static final String SOUS_GROUPE_CIQUAL_LAITS = "0501";

    /**
     * Unité d'un aliment Ciqual : millilitre pour les boissons et les laits, gramme pour le reste. Ciqual donne
     * toujours des valeurs pour 100 g ; pour un liquide, 100 ml sont assimilés à 100 g (US-02.4).
     */
    public static UniteMesureEnum depuisSousGroupeCiqual(String codeSousGroupe) {
        var liquide =
                codeSousGroupe.startsWith(GROUPE_CIQUAL_BOISSONS) || codeSousGroupe.equals(SOUS_GROUPE_CIQUAL_LAITS);
        return liquide ? MILLILITRE : GRAMME;
    }
}
