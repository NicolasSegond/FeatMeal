package com.fitmeal.ingredient;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Ingredient {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Setter(AccessLevel.NONE)
    private Long id;

    private String nom;

    @Column(name = "calories_100g")
    private double calories100g;

    @Column(name = "proteines_100g")
    private double proteines100g;

    @Column(name = "glucides_100g")
    private double glucides100g;

    @Column(name = "lipides_100g")
    private double lipides100g;

    @Enumerated(EnumType.STRING)
    private Rayon rayon;

    @Enumerated(EnumType.STRING)
    private UniteMesure uniteMesure;

    private String codeBarres;

    /** Poids d'une pièce en grammes, pour les ingrédients en PIECE (RG-05). */
    @Column(name = "poids_unitaire_g")
    private Double poidsUnitaireG;

    /** Quantité vendue en magasin, exprimée dans {@link #uniteMesure} (RG-11). */
    private Double conditionnement;

    @Enumerated(EnumType.STRING)
    private SourceIngredient source;
}
