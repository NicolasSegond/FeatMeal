package com.fitmeal.ingredient.client;

import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.core.io.Resource;

/**
 * @param fichier CSV de la table Ciqual, généré par {@code backend/scripts/ciqual/generer_csv_ciqual.py}
 * @param importAuDemarrage importe les aliments absents du référentiel à chaque démarrage de l'API
 */
@ConfigurationProperties("fitmeal.ciqual")
public record CiqualProperties(Resource fichier, boolean importAuDemarrage) {}
