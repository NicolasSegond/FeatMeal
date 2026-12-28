package com.fitmeal.ingredient.entity;

import java.util.Map;

public enum RayonEnum {
    FRAIS,
    EPICERIE,
    FRUITS_LEGUMES,
    VIANDES_POISSONS,
    SURGELES,
    BOISSONS,
    AUTRE;

    /**
     * Rayon par défaut d'un aliment Ciqual, par code de groupe (2 chiffres) ou de sous-groupe (4 chiffres) : le
     * sous-groupe l'emporte quand il est listé (US-02.4).
     */
    private static final Map<String, RayonEnum> RAYON_PAR_GROUPE_CIQUAL = Map.ofEntries(
            Map.entry("01", FRAIS), // entrées et plats composés
            Map.entry("02", FRUITS_LEGUMES), // fruits, légumes, légumineuses et oléagineux
            Map.entry("0203", EPICERIE), // légumineuses
            Map.entry("0205", EPICERIE), // fruits à coque et graines oléagineuses
            Map.entry("03", EPICERIE), // produits céréaliers
            Map.entry("04", VIANDES_POISSONS), // viandes, œufs, poissons et assimilés
            Map.entry("0410", FRAIS), // œufs
            Map.entry("0411", FRAIS), // substituts de produits carnés
            Map.entry("05", FRAIS), // produits laitiers et assimilés
            Map.entry("06", BOISSONS), // eaux et autres boissons
            Map.entry("07", EPICERIE), // produits sucrés
            Map.entry("08", SURGELES), // glaces et sorbets
            Map.entry("09", EPICERIE), // matières grasses
            Map.entry("0901", FRAIS), // beurres
            Map.entry("0903", FRAIS), // margarines
            Map.entry("10", EPICERIE), // aides culinaires et ingrédients divers
            Map.entry("11", EPICERIE)); // aliments infantiles

    public static RayonEnum depuisSousGroupeCiqual(String codeSousGroupe) {
        var codeGroupe = codeSousGroupe.substring(0, 2);
        return RAYON_PAR_GROUPE_CIQUAL.getOrDefault(
                codeSousGroupe, RAYON_PAR_GROUPE_CIQUAL.getOrDefault(codeGroupe, AUTRE));
    }
}
