package com.fitmeal.ingredient.service;

import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

import com.fitmeal.ingredient.client.CiqualProperties;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ImportCiqualAuDemarrageTests {

    @Mock
    private ImportCiqualService importCiqualService;

    @Test
    void importeAuDemarrageQuandLaConfigurationLeDemande() {
        new ImportCiqualAuDemarrage(new CiqualProperties(null, true), importCiqualService).run(null);

        verify(importCiqualService).importer();
    }

    @Test
    void nImportePasQuandLaConfigurationLeDesactive() {
        new ImportCiqualAuDemarrage(new CiqualProperties(null, false), importCiqualService).run(null);

        verify(importCiqualService, never()).importer();
    }
}
