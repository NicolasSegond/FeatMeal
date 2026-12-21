package com.fitmeal.common.error;

import java.time.Instant;
import java.util.List;

/** Format d'erreur unique de l'API (US-01.3). {@code champs} est vide hors erreur de validation. */
public record ApiError(int code, String message, Instant horodatage, List<ChampInvalide> champs) {

    public record ChampInvalide(String champ, String message) {}

    public static ApiError of(int code, String message) {
        return of(code, message, List.of());
    }

    public static ApiError of(int code, String message, List<ChampInvalide> champs) {
        return new ApiError(code, message, Instant.now(), champs);
    }
}
