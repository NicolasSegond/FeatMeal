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

    /** Ingrédient saisi à la main : la source est toujours MANUEL et le nom est débarrassé des espaces autour. */
    public static Ingredient creerManuel(
            String nom,
            ValeursNutritionnelles valeursNutritionnelles,
            RayonEnum rayon,
            UniteMesureEnum uniteMesure,
            String codeBarres,
            Double poidsUnitaireG,
            Double conditionnement) {
        var ingredient = new Ingredient();
        ingredient.nom = nom.strip();
        ingredient.valeursNutritionnelles = valeursNutritionnelles;
        ingredient.rayon = rayon;
        ingredient.uniteMesure = uniteMesure;
        ingredient.codeBarres = codeBarres;
        ingredient.poidsUnitaireG = poidsUnitaireG;
        ingredient.conditionnement = conditionnement;
        ingredient.source = SourceIngredientEnum.MANUEL;
        return ingredient;
    }
}
