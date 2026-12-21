package com.fitmeal.common.error;

/** La requête entre en conflit avec l'état des données (doublon, ressource utilisée…) : traduite en 409. */
public class ConflictException extends RuntimeException {

    public ConflictException(String message) {
        super(message);
    }
}
