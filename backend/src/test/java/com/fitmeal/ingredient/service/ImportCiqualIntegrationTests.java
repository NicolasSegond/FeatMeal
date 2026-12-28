package com.fitmeal.ingredient.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.fitmeal.IntegrationTest;
import com.fitmeal.ingredient.client.CiqualClient;
import com.fitmeal.ingredient.client.CiqualProperties;
import com.fitmeal.ingredient.entity.Ingredient;
import com.fitmeal.ingredient.entity.RayonEnum;
import com.fitmeal.ingredient.entity.SourceIngredientEnum;
import com.fitmeal.ingredient.entity.UniteMesureEnum;
import com.fitmeal.ingredient.entity.ValeursNutritionnelles;
import com.fitmeal.ingredient.repository.IngredientRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.io.ClassPathResource;

@IntegrationTest
class ImportCiqualIntegrationTests {

    private static final int NB_INGREDIENTS_DEMO = 20;

    @Autowired
    private IngredientRepository ingredientRepository;

    @Test
    void importeLesAlimentsCompletsAvecRayonEtUnite() {
        var importes = service("ciqual/ciqual-test.csv").importer();

        assertThat(importes).isEqualTo(3);
        assertThat(ingredientRepository.count()).isEqualTo(NB_INGREDIENTS_DEMO + 3);
        var pommeDeTerre = parCode(4008);
        assertThat(pommeDeTerre.getNom()).isEqualTo("Pomme de terre, sans peau, crue");
        assertThat(pommeDeTerre.getSource()).isEqualTo(SourceIngredientEnum.CIQUAL);
        assertThat(pommeDeTerre.getRayon()).isEqualTo(RayonEnum.FRUITS_LEGUMES);
        assertThat(pommeDeTerre.getUniteMesure()).isEqualTo(UniteMesureEnum.GRAMME);
        assertThat(pommeDeTerre.getValeursNutritionnelles())
                .isEqualTo(new ValeursNutritionnelles(80.5, 2.16, 16.2, 0.18));
        assertThat(parCode(5010).getUniteMesure()).isEqualTo(UniteMesureEnum.MILLILITRE);
        assertThat(parCode(22000).getRayon()).isEqualTo(RayonEnum.FRAIS);
    }

    @Test
    void ignoreLesAlimentsIncompletsEtGardeLIngredientDuMemeNom() {
        service("ciqual/ciqual-test.csv").importer();

        var codes = ingredientRepository.trouverCodesCiqual();
        assertThat(codes).doesNotContain(1000, 9999); // Pastis sans calories, TOMATE déjà dans les données de démo
        assertThat(ingredientRepository.findAll())
                .filteredOn(ingredient -> ingredient.getNom().equalsIgnoreCase("tomate"))
                .singleElement()
                .extracting(Ingredient::getSource)
                .isEqualTo(SourceIngredientEnum.MANUEL);
    }

    @Test
    void neCreePasDeDoublonQuandLImportEstRelance() {
        var service = service("ciqual/ciqual-test.csv");
        service.importer();

        var importesAuSecondPassage = service.importer();

        assertThat(importesAuSecondPassage).isZero();
        assertThat(ingredientRepository.count()).isEqualTo(NB_INGREDIENTS_DEMO + 3);
    }

    @Test
    void importeLaTableCiqualLivreeAvecLApplication() {
        var importes = service("ciqual/ciqual.csv").importer();

        assertThat(importes).isEqualTo(2298);
    }

    private ImportCiqualService service(String fichier) {
        var client = new CiqualClient(new CiqualProperties(new ClassPathResource(fichier), true));
        return new ImportCiqualService(client, ingredientRepository);
    }

    private Ingredient parCode(int codeCiqual) {
        return ingredientRepository.findAll().stream()
                .filter(ingredient -> Integer.valueOf(codeCiqual).equals(ingredient.getCodeCiqual()))
                .findFirst()
                .orElseThrow();
    }
}
