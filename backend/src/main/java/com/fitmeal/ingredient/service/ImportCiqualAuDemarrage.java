package com.fitmeal.ingredient.service;

import com.fitmeal.ingredient.client.CiqualProperties;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

/**
 * Lance l'import Ciqual une fois l'application démarrée (et le schéma migré par Flyway), si la configuration le
 * demande.
 */
@Component
@RequiredArgsConstructor
class ImportCiqualAuDemarrage implements ApplicationRunner {

    private final CiqualProperties ciqualProperties;

    private final ImportCiqualService importCiqualService;

    @Override
    public void run(ApplicationArguments arguments) {
        if (ciqualProperties.importAuDemarrage()) {
            importCiqualService.importer();
        }
    }
}
