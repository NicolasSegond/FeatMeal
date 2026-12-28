package com.fitmeal.armoire.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import java.time.LocalDate;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** Lot d'un ingrédient dans l'armoire d'un utilisateur, pour une date de péremption donnée (EF-B4). */
@Entity
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ProduitArmoire {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id")
    private Long userId;

    @Column(name = "ingredient_id")
    private Long ingredientId;

    /** Exprimée dans l'unité de mesure de l'ingrédient (gramme, millilitre ou pièce). */
    private double quantiteDisponible;

    private LocalDate datePeremption;

    public static ProduitArmoire creer(Long userId, Long ingredientId, double quantite, LocalDate datePeremption) {
        verifierPositive(quantite);
        var produit = new ProduitArmoire();
        produit.userId = userId;
        produit.ingredientId = ingredientId;
        produit.quantiteDisponible = quantite;
        produit.datePeremption = datePeremption;
        return produit;
    }

    /** Même ingrédient et même date de péremption : la quantité s'ajoute au lot existant (US-03.1). */
    public void ajouter(double quantite) {
        verifierPositive(quantite);
        quantiteDisponible += quantite;
    }

    private static void verifierPositive(double quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive : " + quantite);
        }
    }
}
