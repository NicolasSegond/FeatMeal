package com.fitmeal.armoire.exception;

import com.fitmeal.common.error.ResourceNotFoundException;

public class ProduitArmoireIntrouvableException extends ResourceNotFoundException {

    public ProduitArmoireIntrouvableException(Long id) {
        super("Produit introuvable dans l'armoire : " + id);
    }
}
