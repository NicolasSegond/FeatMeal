# FitMeal

« Qu'est-ce que je mange, avec ce que j'ai, pour atteindre mon objectif ? »

Cahier des charges, backlog et roadmap : dossier [`docs/`](docs).

## Démarrer

Prérequis : Docker, et un JDK 21 pour l'IDE et les tests (`sudo apt install openjdk-21-jdk`). Maven est fourni par `./mvnw`.

```bash
cp .env.example .env            # une seule fois, puis choisir DB_PASSWORD
docker compose up --build --watch
```

Swagger UI : <http://localhost:8080/swagger-ui.html>

Chaque fichier enregistré dans `backend/src` recompile et relance l'API ; un changement de `pom.xml` reconstruit l'image. Débogueur : configuration *Remote JVM Debug* d'IntelliJ sur le port 5005.

Pour lancer l'API hors de Docker : `docker compose up -d db`, puis `cd backend && ./mvnw spring-boot:run`.

| Besoin | Commande |
|---|---|
| Formater le code | `cd backend && ./mvnw spotless:apply` |
| Lancer les tests, le contrôle du format et Checkstyle (Docker requis) | `cd backend && ./mvnw verify` |
| Voir la couverture | `backend/target/site/jacoco/index.html`, après les tests |
| Repartir d'une base neuve | `docker compose down -v`, **efface les données locales** |

Le mot de passe PostgreSQL est fixé à la création de la base : après un changement de `DB_PASSWORD`, repartir d'une base neuve.

## Stack

Java 21, Spring Boot 4.2, Spring Data JPA, Flyway, PostgreSQL 16, springdoc, JUnit 5, Mockito, Testcontainers,
Spotless (palantir-java-format) et Checkstyle.

## Organisation du code

Un package par domaine dans `backend/src/main/java/com/fitmeal`, puis un sous-package par rôle technique :

```
com/fitmeal/
├── common/          config/ (configuration transverse), error/ (format d'erreur ApiError, exceptions de base)
├── user/            utilisateur et CurrentUserService (entity/, repository/, service/)
├── armoire/         stock d'ingrédients de l'utilisateur, un lot par ingrédient et date de péremption
└── ingredient/      référentiel d'ingrédients, exemple à suivre pour les autres domaines
    ├── controller/  IngredientController
    ├── service/     IngredientService
    ├── repository/  IngredientRepository
    ├── entity/      Ingredient, ValeursNutritionnelles, RayonEnum…
    ├── dto/         CreerIngredientRequest, IngredientResponse
    ├── mapper/      IngredientMapper
    └── exception/   IngredientIntrouvableException, IngredientEnDoubleException
```

Principales conventions (toutes les règles sont dans [`CLAUDE.md`](CLAUDE.md)) :

- Sens unique `controller` → `service` → `repository` / `entity`. Une entité ne sort jamais d'un service : l'API
  reçoit et renvoie des records (`dto/`), convertis par le `mapper/`.
- Les entités n'ont pas de setters publics : elles se créent et se modifient par des méthodes métier
  (`Ingredient.creerManuel(...)`).
- Un domaine n'utilise que le service d'un autre domaine, jamais son repository ni ses entités.
- L'utilisateur courant vient toujours de `CurrentUserService`. C'est l'utilisateur démo jusqu'au sprint 6, où seule
  cette classe changera pour lire le JWT.
- Toute évolution du schéma est une nouvelle migration `V<n>__description.sql`. Ne jamais modifier une migration déjà
  fusionnée.
- Tests : test unitaire de l'entité (`IngredientTests`), Mockito pour le service (`IngredientServiceTests`),
  `@IntegrationTest` pour l'API avec un vrai PostgreSQL (`IngredientIntegrationTests`).
- Mise en forme par Spotless et qualité par Checkstyle (`backend/config/checkstyle/checkstyle.xml`) : `./mvnw verify`
  échoue en cas d'écart.
- Une branche par story, créée depuis `develop` (`US-02.2-creer-ingredient`), avec l'ID de la story dans les messages
  de commit.

## Données nutritionnelles

Au démarrage, l'API importe dans le référentiel les aliments de la **table Ciqual** de l'ANSES absents de la base
(2 298 aliments dont les calories, protéines, glucides et lipides sont connus ; aucun doublon au redémarrage).

- Source : Anses. 2020. Table de composition nutritionnelle des aliments Ciqual. Licence
  [CC-BY 4.0](https://creativecommons.org/licenses/by/4.0/), <https://zenodo.org/records/4770600>.
- Fichier : `backend/src/main/resources/ciqual/ciqual.csv`, généré depuis l'archive XML officielle par
  `backend/scripts/ciqual/generer_csv_ciqual.py` (à relancer pour passer à une nouvelle version de la table).
- Désactiver l'import : `fitmeal.ciqual.import-au-demarrage: false` (c'est le cas dans les tests).

## Avancement

| Story | Sprint | État |
|---|---|---|
| US-01.1 Projet et base de données | 1 | Fait |
| US-01.2 Swagger | 1 | Fait |
| US-01.4 Flyway et données de démo | 1 | Fait |
| US-02.1 Rechercher un ingrédient | 1 | Fait |
| US-02.2 Créer un ingrédient | 1 | Fait |
| US-02.3 Modifier ou supprimer un ingrédient | 1 | Fait (refus de suppression : armoire branchée, recettes à venir) |
| US-02.4 Importer la table Ciqual | 1 | Fait |
| US-03.1 Ajouter un produit au placard | 1 | Fait |
| US-03.2 Consulter mon placard | 1 | **À faire ensuite** |
| US-03.3 Mettre à jour ou retirer un produit | 1 | À faire |
| US-01.3 Erreurs au format commun | 2 | Base en place (400, 404, 409, 500), à compléter au fil des stories |
