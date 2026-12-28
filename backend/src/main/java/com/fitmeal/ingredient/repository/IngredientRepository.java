package com.fitmeal.ingredient.repository;

import com.fitmeal.ingredient.entity.Ingredient;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Limit;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface IngredientRepository extends JpaRepository<Ingredient, Long> {

    /** Ingrédients dont le nom contient le texte, sans tenir compte des majuscules ni des accents. */
    @Query("""
            select i from Ingredient i
            where locate(lower(function('unaccent', :texte)), lower(function('unaccent', i.nom))) > 0
            order by i.nom
            """)
    List<Ingredient> rechercherParNom(String texte, Limit limite);

    /** Même règle que l'index unique ux_ingredient_nom : le nom est comparé sans tenir compte de la casse. */
    boolean existsByNomIgnoreCase(String nom);

    boolean existsByCodeBarres(String codeBarres);

    boolean existsByNomIgnoreCaseAndIdNot(String nom, Long id);

    boolean existsByCodeBarresAndIdNot(String codeBarres, Long id);

    @Query("select i.codeCiqual from Ingredient i where i.codeCiqual is not null")
    Set<Integer> trouverCodesCiqual();

    /** En minuscules, comme l'index unique ux_ingredient_nom. */
    @Query("select lower(i.nom) from Ingredient i")
    Set<String> trouverNomsEnMinuscules();
}
