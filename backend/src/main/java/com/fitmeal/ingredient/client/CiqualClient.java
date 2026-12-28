package com.fitmeal.ingredient.client;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

/** Lit le CSV de la table Ciqual : séparateur « ; », UTF-8, une ligne d'en-tête, aucun champ entre guillemets. */
@Component
@RequiredArgsConstructor
public class CiqualClient {

    private static final String VALEUR_INCONNUE = "-";

    private static final String TRACES = "traces";

    private static final String INFERIEUR_A = "<";

    private final CiqualProperties properties;

    public List<AlimentCiqual> lireAliments() {
        try (var flux = properties.fichier().getInputStream()) {
            return new String(flux.readAllBytes(), StandardCharsets.UTF_8)
                    .lines()
                    .skip(1)
                    .filter(ligne -> !ligne.isBlank())
                    .map(CiqualClient::lireLigne)
                    .toList();
        } catch (IOException e) {
            throw new UncheckedIOException("Lecture impossible du fichier Ciqual " + properties.fichier(), e);
        }
    }

    private static AlimentCiqual lireLigne(String ligne) {
        var champs = ligne.split(";", -1);
        return new AlimentCiqual(
                Integer.valueOf(champs[0]),
                champs[1],
                champs[3],
                lireTeneur(champs[4]),
                lireTeneur(champs[5]),
                lireTeneur(champs[6]),
                lireTeneur(champs[7]));
    }

    /**
     * Traduit une teneur Ciqual : « 18,3 » vaut 18.3, « traces » et « &lt; 0,5 » (sous le seuil de mesure) valent 0, «
     * - » (inconnue) vaut {@code null}.
     */
    static Double lireTeneur(String teneur) {
        var valeur = teneur.strip();
        if (valeur.equals(VALEUR_INCONNUE)) {
            return null;
        }
        if (valeur.equals(TRACES) || valeur.startsWith(INFERIEUR_A)) {
            return 0.0;
        }
        return Double.valueOf(valeur.replace(',', '.'));
    }
}
