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
| Lancer les tests (Docker requis) | `cd backend && ./mvnw verify` |
| Voir la couverture | `backend/target/site/jacoco/index.html`, après les tests |
| Repartir d'une base neuve | `docker compose down -v`, **efface les données locales** |

Le mot de passe PostgreSQL est fixé à la création de la base : après un changement de `DB_PASSWORD`, repartir d'une base neuve.

## Stack

Java 21, Spring Boot 4.2, Spring Data JPA, Flyway, PostgreSQL 16, springdoc, JUnit 5, Mockito, Testcontainers.

## Organisation du code

Un package par domaine dans `backend/src/main/java/com/fitmeal`, avec à l'intérieur les couches controller → service → repository :

- `common/error` : format d'erreur unique (`ApiError`) et traduction des exceptions en codes HTTP
- `common/config` : configuration transverse
- `user` : utilisateur et `CurrentUserService`
- `ingredient` : référentiel d'ingrédients, **exemple à suivre pour les autres domaines**

Conventions :

- Une entité ne sort jamais d'un service : les entrées et sorties de l'API sont des records (`XxxRequest`, `XxxResponse`).
- L'utilisateur courant vient toujours de `CurrentUserService`. C'est l'utilisateur démo jusqu'au sprint 6, où seule cette classe changera pour lire le JWT.
- Toute évolution du schéma est une nouvelle migration `V<n>__description.sql`. Ne jamais modifier une migration déjà fusionnée.
- Tests : Mockito pour la logique d'un service (`IngredientServiceTests`), `@IntegrationTest` pour l'API avec un vrai PostgreSQL (`IngredientIntegrationTests`).
- Une branche par story, créée depuis `develop` (`US-02.2-creer-ingredient`), avec l'ID de la story dans les messages de commit.

## Avancement

| Story | Sprint | État |
|---|---|---|
| US-01.1 Projet et base de données | 1 | Fait |
| US-01.2 Swagger | 1 | Fait |
| US-01.4 Flyway et données de démo | 1 | Fait |
| US-02.1 Rechercher un ingrédient | 1 | Fait |
| US-02.2 Créer un ingrédient | 1 | **À faire ensuite** (ajouter l'erreur 409) |
| US-02.3 Modifier ou supprimer un ingrédient | 1 | À faire |
| US-02.4 Importer la table Ciqual | 1 | À faire |
| US-03.1 à US-03.3 Armoire | 1 | À faire |
| US-01.3 Erreurs au format commun | 2 | Base en place (400, 404, 500), à compléter au fil des stories |
