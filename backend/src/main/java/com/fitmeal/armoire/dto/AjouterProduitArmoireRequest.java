package com.fitmeal.armoire.dto;

import jakarta.validation.constraints.FutureOrPresent;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;

/** @param quantite exprimée dans l'unité de mesure de l'ingrédient (gramme, millilitre ou pièce) */
public record AjouterProduitArmoireRequest(
        @NotNull Long ingredientId,
        @NotNull @Positive Double quantite,

        @NotNull @FutureOrPresent(message = "ne doit pas être une date passée")
        LocalDate datePeremption) {}
