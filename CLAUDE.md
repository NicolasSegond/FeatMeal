# CLAUDE.md

FitMeal : API REST (armoire, plats générés par IA, courses, suivi sportif). Monorepo, seul `backend/` existe pour l'instant.
Besoin fonctionnel : `docs/` (cahier des charges, backlog, roadmap, en .docx). Avancement des stories : tableau du `README.md`.

## Stack

Java 21, Spring Boot 4.2 (Spring MVC, pas WebFlux), Spring Data JPA, Flyway, PostgreSQL 16, Lombok, springdoc,
JUnit 5, Mockito, AssertJ, Testcontainers, JaCoCo, Spotless (palantir-java-format), Checkstyle.

## Commandes

Toujours depuis `backend/`, toujours avec `./mvnw` (jamais `mvn`).

| Besoin | Commande |
|---|---|
| Formater le code | `./mvnw spotless:apply` |
| Vérifier la qualité seule | `./mvnw checkstyle:check` |
| Tout vérifier : tests, format, Checkstyle (Docker requis) | `./mvnw verify` |
| Une classe / un test | `./mvnw test -Dtest=IngredientServiceTests` / `-Dtest='IngredientServiceTests#refuseUnNomDejaUtilise'` |
| Lancer l'API (base dans Docker) | `docker compose up -d db` à la racine, puis `./mvnw spring-boot:run` |
| Tout lancer avec rechargement | `docker compose up --build --watch` à la racine |

Avant de dire qu'une tâche est terminée : `./mvnw spotless:apply` puis `./mvnw verify` passent.
Ne jamais désactiver une règle Checkstyle ou Spotless pour faire passer le build : corriger le code. Ne jamais lancer
`docker compose down -v` (efface la base locale).

## Architecture cible

> `ingredient` suit cette organisation et sert de modèle. Tout domaine qui ne la suit pas encore est migré quand une
> story le touche, dans un commit de refactoring séparé (`refactor(US-xx.x) : …`) qui ne change aucun comportement.

### Un package par domaine, puis un sous-package par rôle technique

```
com.fitmeal
├── FitMealApplication.java
├── common/                      transverse, sans aucune logique métier
│   ├── config/                  configuration Spring (OpenAPI, Jackson…)
│   ├── error/                   ApiError, exceptions de base (NotFound, Conflict…), GlobalExceptionHandler
│   └── security/                (sprint 6) JWT, CurrentUserService
└── <domaine>/                   ingredient, armoire, plat, courses, sport, user…
    ├── controller/              <Domaine>Controller
    ├── service/                 <Domaine>Service : cas d'usage, transactions
    ├── repository/              <Domaine>Repository : interface Spring Data
    ├── entity/                  entités JPA, enums, value objects (records)
    ├── dto/                     records <Action><Domaine>Request, <Domaine>Response
    ├── mapper/                  <Domaine>Mapper : entité <-> DTO
    ├── exception/               exceptions métier du domaine (<Domaine>IntrouvableException…)
    └── client/                  seulement si besoin : appels externes, imports
                                 (ex. import Ciqual, client Open Food Facts, client IA)
```

Pas de dossier `controller/`, `service/`… à la racine de `com.fitmeal` : tout dossier technique vit dans un domaine.
Ne créer un sous-package que lorsqu'il a au moins une classe.

### Règles de dépendance

- Sens unique : `controller` → `service` → `repository` / `entity`. `mapper` et `dto` sont utilisés par le
  `controller` et le `service`, jamais par une entité ou un repository.
- Le controller n'appelle que son service. Il ne voit jamais une entité ni un repository.
- **Entre domaines** : un domaine n'utilise que le `service` d'un autre domaine (ou un événement Spring), jamais son
  repository, son entité ni ses DTO internes. En base, on se référence par identifiant (`Long ingredientId`), pas par
  relation JPA, sauf décision explicite notée dans la story.
- `common` ne dépend d'aucun domaine.

### Responsabilités

- **Controller** : routes, `@Valid`, codes HTTP, OpenAPI (`@Tag`, `@Operation`, un `@ApiResponse` par code d'erreur
  avec `ApiError` en schéma). Création → `201 Created` + en-tête `Location`. Aucune règle métier, aucun `if` métier.
- **DTO** : records purs, sans logique ni dépendance vers les entités. La conversion vit dans `<Domaine>Mapper`
  (composant Spring `@Component`, ou méthodes statiques).
- **Service** : reçoit et renvoie des DTO, jamais une entité. Un cas d'usage par méthode publique, nommée par
  l'action métier (`creer`, `modifier`, `ajouterALArmoire`). `@Transactional(readOnly = true)` sur la classe,
  `@Transactional` sur les méthodes qui écrivent. Vérifie ce qui demande la base (unicité, existence), délègue le
  reste à l'entité.
- **Entité** : pas de setters publics. Construction par méthode de fabrique (`Ingredient.creer(...)`), modification par
  méthodes métier (`modifierValeursNutritionnelles(...)`) qui garantissent les invariants et les règles `RG-xx`.
  Constructeur sans argument `protected` pour JPA.
- **Exceptions** : chaque domaine définit ses exceptions dans `exception/` (`IngredientIntrouvableException extends
  ResourceNotFoundException`), avec un message en français pour l'utilisateur. `GlobalExceptionHandler` traduit tout
  en `ApiError` : on ne construit jamais une réponse d'erreur à la main.

### Règles transverses

- Validation à deux niveaux : format dans le DTO (Bean Validation), règles métier dans l'entité / le service. Champs
  numériques obligatoires des DTO en `Double` avec `@NotNull` (un `double` absent vaudrait 0 sans erreur).
- Utilisateur courant : uniquement via `CurrentUserService`, jamais un id en dur ni passé par le client.
- Une règle d'unicité ou d'intégrité est vérifiée dans le service (message clair) **et** garantie en base.
- Pagination (`Pageable`, `Page<…Response>`) pour toute liste qui peut grossir.
- Configuration : pas de valeur magique, `@ConfigurationProperties` typées (`fitmeal.*`) plutôt que `@Value`.

## Base de données

- Le schéma appartient à Flyway ; Hibernate est en `ddl-auto: validate`. Toute évolution = un nouveau fichier
  `V<n>__description_en_snake_case.sql` dans `src/main/resources/db/migration`.
- **Ne jamais modifier une migration déjà fusionnée** dans `develop` : en écrire une nouvelle.
- Tables et colonnes en snake_case français. Les contraintes SQL (`NOT NULL`, `CHECK`, `UNIQUE`, clés étrangères)
  reflètent les règles métier. Index sur toute colonne de recherche ou de clé étrangère.
- Enums stockés en texte (`@Enumerated(EnumType.STRING)`). `open-in-view` est désactivé : le service charge tout ce
  dont la réponse a besoin (attention aux N+1 : `@EntityGraph` ou `join fetch`).

## Qualité de code

- **Mise en forme : Spotless décide**, ne pas formater à la main (palantir-java-format : 4 espaces, 120 colonnes,
  imports triés). `./mvnw verify` échoue si un fichier n'est pas formaté.
- **Checkstyle** (`backend/config/checkstyle/checkstyle.xml`) bloque le build : imports inutiles ou en `*`, nommage,
  méthodes > 40 lignes, complexité cyclomatique > 10, plus de 7 paramètres, `if` imbriqués sur plus de 2 niveaux,
  `System.out`, `printStackTrace`, `@Data` / `@Value` Lombok. Une violation se corrige en découpant le code.
- Nommage : voir « Conventions de nommage » ci-dessous.
- Injection par constructeur uniquement (`@RequiredArgsConstructor` + `private final`), jamais `@Autowired` sur un champ.
- Lombok limité à `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PROTECTED)`, `@Slf4j`.
- Records pour tout objet immuable. `var` quand le type se lit à droite. Streams plutôt que boucles d'accumulation.
- Jamais `null` renvoyé par une méthode publique : `Optional` dans les repositories, exception dans les services.
- Logs : `@Slf4j`, `debug` pour le détail, `warn` / `error` avec l'exception ; jamais de donnée personnelle.
- Commentaires : Javadoc courte sur le *pourquoi* (règle `RG-xx`, story `US-xx.x`), jamais de paraphrase ni de code
  commenté.

## Conventions de nommage

Le métier en **français** (`rechercher`, `NB_MAX_RESULTATS`), les suffixes de rôle technique en anglais. Un nom dit
*ce que fait* le type, jamais *quelle sorte* de type c'est : pas de suffixe `Interface`, `Impl`, `Dto`, `Entity`, ni
de préfixe `I`. **Seule exception : les enums prennent le suffixe `Enum`**, pour les distinguer des entités qui
partagent le package `entity/`.

| Élément | Convention | Exemple |
|---|---|---|
| Entité | nom métier au singulier | `Ingredient`, `Plat` |
| Enum | nom métier au singulier + `Enum` ; constantes en `MAJUSCULES_SNAKE` | `RayonEnum.FRUITS_LEGUMES`, `UniteMesureEnum` |
| Record de valeur | nom métier | `ValeursNutritionnelles` |
| Interface | nom du rôle | `IngredientRepository`, `GenerateurDePlats` |
| Implémentation d'une interface | précise *comment* elle le fait | `GenerateurDePlatsOpenAi`, `GenerateurDePlatsFactice` |
| Controller / Service / Repository / Mapper | `<Domaine>` + rôle | `IngredientController`, `IngredientMapper` |
| DTO d'entrée | `<Action><Domaine>Request` | `CreerIngredientRequest`, `ModifierIngredientRequest` |
| DTO de sortie | `<Domaine>Response`, ou `<Domaine><Vue>Response` si plusieurs vues | `IngredientResponse`, `PlatResumeResponse` |
| Exception | `<Domaine><Problème>Exception` | `IngredientIntrouvableException`, `IngredientEnDoubleException` |
| Client externe | `<Service>Client` | `OpenFoodFactsClient` |
| Propriétés de config | `<Domaine>Properties` (`@ConfigurationProperties`) | `IaProperties` |
| Méthode | verbe à l'infinitif ; booléen en `est…` / `a…` / `peut…` | `creer`, `estPerime()`, `peutEtreCuisine()` |
| Constante | `MAJUSCULES_SNAKE` | `NB_MAX_RESULTATS` |
| Package | minuscules, un seul mot | `ingredient`, `armoire` |
| Test unitaire / d'intégration | `<Classe>Tests` / `<Domaine>IntegrationTests` | `IngredientServiceTests` |
| Migration Flyway | `V<n>__verbe_complement.sql` | `V3__ajouter_table_armoire.sql` |

### Enums

- **Nom** : nom métier au singulier suivi de `Enum` (`RayonEnum`, pas `Rayon` ni `RayonsEnum`). Préfixer par le
  domaine seulement si le nom seul est ambigu (`SourceIngredientEnum`, car `SourceEnum` ne dit rien).
- **Constantes** : `MAJUSCULES_SNAKE`, sans accent ni abréviation obscure (`FRUITS_LEGUMES`, `GRAMME`, `PIECE`).
  Un sigle connu reste en sigle (`OFF` pour Open Food Facts, expliqué en Javadoc).
- **Place** : dans `entity/` du domaine qui le possède. Un enum partagé par plusieurs domaines va dans `common/`.
- **Javadoc** : une ligne sur l'enum si le sens n'est pas évident, et sur chaque constante qui ne s'explique pas
  d'elle-même.
- **Base et API** : stocké en texte (`@Enumerated(EnumType.STRING)`, colonne `VARCHAR(30)`), exposé tel quel dans
  le JSON. Le nom d'une constante est donc un **contrat** : la renommer ou la supprimer exige une migration Flyway
  des données (`UPDATE …`) et casse les clients de l'API. Ajouter une constante est sans risque.
- **Comportement** : un enum peut porter des champs et des méthodes quand la règle dépend de la constante
  (`UniteMesureEnum.GRAMME.convertirEnGrammes(…)`), plutôt qu'un `switch` répété dans les services. Un libellé
  d'affichage éventuel est un champ (`"Fruits et légumes"`), jamais déduit du nom de la constante.

## Tests

- Toute story livre ses tests. Classes `XxxTests`, même package que la classe testée ; méthodes nommées par le
  comportement en français (`refuseUnNomExistantQuelleQueSoitLaCasse`), sans préfixe `test`.
- **Entité** : tests unitaires purs de ses méthodes métier, sans mock ni Spring.
- **Service** : Mockito (`@ExtendWith(MockitoExtension.class)`) pour l'orchestration du service.
- **API** : `@IntegrationTest` (PostgreSQL via Testcontainers, MockMvc, rollback après chaque test). Vérifier code HTTP,
  corps JSON et format `ApiError` des erreurs.
- AssertJ pour les assertions, `jsonPath` pour MockMvc, blocs arrange / act / assert séparés par une ligne vide.
- Les tests d'intégration s'appuient sur `V2__donnees_demo.sql` : y ajouter une ligne peut changer des comptes attendus.
- Ne jamais désactiver ou affaiblir un test pour le faire passer.

## Git

- Une branche par story depuis `develop` : `US-<epic>.<n>-description-courte`. PR vers `develop` ; `main` ne reçoit
  que des versions.
- Un commit = un seul type de changement. Titre en français, à l'infinitif, sans point final :

  | Type de changement | Titre |
  |---|---|
  | Fonctionnalité d'une story | `US-02.2 : créer un ingrédient` |
  | Refactoring sans changement de comportement | `refactor(US-02.2) : organiser le domaine ingredient par rôle technique` |
  | Outillage, build, dépendances | `chore : ajouter Checkstyle et Spotless` |
  | Documentation seule | `docs : ajouter le CLAUDE.md` |
  | Correction d'un bug | `fix(US-02.1) : rechercher sans tenir compte des accents` |
  | Tests seuls | `test(US-02.2) : couvrir le conflit de code-barres` |

  Puis une ligne vide et une liste à puces de ce qui change (pour l'utilisateur dans un commit de story).
- Ne jamais mélanger dans un commit un reformatage, un refactoring et une fonctionnalité. Chaque commit compile et
  passe `./mvnw verify`.
- Pas de ligne `Co-Authored-By` ni de mention d'IA dans les commits et les PR.
- À la fin d'une story, mettre à jour le tableau « Avancement » du `README.md`.
- Ne jamais committer `.env` ni `.idea/`.
