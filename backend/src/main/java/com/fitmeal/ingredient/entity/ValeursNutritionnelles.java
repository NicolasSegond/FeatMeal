package com.fitmeal.ingredient.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

/** Apports pour 100 g (ou 100 ml) d'un ingrédient. */
@Embeddable
public record ValeursNutritionnelles(
        @Column(name = "calories_100g") double calories100g,
        @Column(name = "proteines_100g") double proteines100g,
        @Column(name = "glucides_100g") double glucides100g,
        @Column(name = "lipides_100g") double lipides100g) {}
