package com.fitmeal.ingredient.service;

import com.fitmeal.ingredient.client.AlimentCiqual;
import com.fitmeal.ingredient.client.CiqualClient;
import com.fitmeal.ingredient.mapper.IngredientMapper;
import com.fitmeal.ingredient.repository.IngredientRepository;
import java.util.Locale;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Importe la table Ciqual dans le référentiel (US-02.4). Seuls les aliments absents sont ajoutés : un redémarrage ne
 * crée pas de doublon, et un ingrédient déjà importé garde les corrections faites par l'utilisateur.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ImportCiqualService {

    private final CiqualClient ciqualClient;

    private final IngredientRepository ingredientRepository;

    /** @return le nombre d'ingrédients créés */
    @Transactional
    public int importer() {
        var aliments = ciqualClient.lireAliments();
        var codesDejaImportes = ingredientRepository.trouverCodesCiqual();
        var nomsPris = ingredientRepository.trouverNomsEnMinuscules();

        var nouveaux = aliments.stream()
                .filter(AlimentCiqual::aSesValeursNutritionnelles)
                .filter(aliment -> !codesDejaImportes.contains(aliment.code()))
                .filter(aliment -> nomLibre(aliment, nomsPris))
                .map(IngredientMapper::depuisCiqual)
                .toList();
        ingredientRepository.saveAll(nouveaux);

        var incomplets = aliments.stream()
                .filter(aliment -> !aliment.aSesValeursNutritionnelles())
                .count();
        log.info(
                "Ciqual : {} aliments importés, {} ignorés faute de valeurs nutritionnelles complètes",
                nouveaux.size(),
                incomplets);
        return nouveaux.size();
    }

    /** Un ingrédient du même nom (saisi à la main, par exemple) est conservé : l'aliment Ciqual est ignoré. */
    private static boolean nomLibre(AlimentCiqual aliment, Set<String> nomsPris) {
        var libre = !nomsPris.contains(aliment.nom().strip().toLowerCase(Locale.ROOT));
        if (!libre) {
            log.warn(
                    "Ciqual : aliment {} ignoré, un ingrédient porte déjà le nom « {} »",
                    aliment.code(),
                    aliment.nom());
        }
        return libre;
    }
}
