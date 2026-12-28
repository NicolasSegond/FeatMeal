package com.fitmeal.armoire.dto;

/** Résultat d'un ajout : {@code nouvelleLigne} est faux quand la quantité s'est ajoutée à un lot existant. */
public record AjoutProduitArmoire(ProduitArmoireResponse produit, boolean nouvelleLigne) {}
