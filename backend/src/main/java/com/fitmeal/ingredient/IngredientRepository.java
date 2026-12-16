package com.fitmeal.ingredient;

import java.util.List;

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

}
