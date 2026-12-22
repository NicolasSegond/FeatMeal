package com.fitmeal.ingredient.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embedded;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Embedded
    private ValeursNutritionnelles valeursNutritionnelles;

    @Enumerated(EnumType.STRING)
    private RayonEnum rayon;

    @Enumerated(EnumType.STRING)
    private UniteMesureEnum uniteMesure;

    private String codeBarres;

    /** Poids d'une pièce en grammes, pour les ingrédients en PIECE (RG-05). */
    @Column(name = "poids_unitaire_g")
    private Double poidsUnitaireG;

    /** Quantité vendue en magasin, exprimée dans {@link #uniteMesure} (RG-11). */
    private Double conditionnement;

    @Enumerated(EnumType.STRING)
    private SourceIngredientEnum source;

    /** Ingrédient saisi à la main : la source est toujours MANUEL. */
    public static Ingredient creerManuel(
            String nom,
            ValeursNutritionnelles valeursNutritionnelles,
            RayonEnum rayon,
            UniteMesureEnum uniteMesure,
            String codeBarres,
            Double poidsUnitaireG,
            Double conditionnement) {
        var ingredient = new Ingredient();
        ingredient.source = SourceIngredientEnum.MANUEL;
        ingredient.modifier(
                nom, valeursNutritionnelles, rayon, uniteMesure, codeBarres, poidsUnitaireG, conditionnement);
        return ingredient;
    }

    /**
     * Remplace toutes les données saisissables, le nom étant débarrassé des espaces autour. La source ne change pas :
     * un aliment Ciqual corrigé reste un aliment Ciqual (US-02.3).
     */
    public void modifier(
            String nom,
            ValeursNutritionnelles valeursNutritionnelles,
            RayonEnum rayon,
            UniteMesureEnum uniteMesure,
            String codeBarres,
            Double poidsUnitaireG,
            Double conditionnement) {
        this.nom = normaliserNom(nom);
        this.valeursNutritionnelles = valeursNutritionnelles;
        this.rayon = rayon;
        this.uniteMesure = uniteMesure;
        this.codeBarres = codeBarres;
        this.poidsUnitaireG = poidsUnitaireG;
        this.conditionnement = conditionnement;
    }

    /** Nom tel qu'il est enregistré : sans les espaces autour. Sert aussi aux vérifications d'unicité. */
    public static String normaliserNom(String nom) {
        return nom.strip();
    }
}
