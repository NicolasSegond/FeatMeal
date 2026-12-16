package com.fitmeal.ingredient;

import java.util.List;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
@Tag(name = "Ingrédients", description = "Référentiel d'ingrédients et valeurs nutritionnelles")
public class IngredientController {

	private final IngredientService ingredientService;

	@GetMapping
	@Operation(summary = "Rechercher des ingrédients par nom",
			description = "Sans tenir compte des majuscules ni des accents. Renvoie 50 résultats au maximum, triés par nom.")
	public List<IngredientResponse> rechercher(@RequestParam(defaultValue = "") String nom) {
		return ingredientService.rechercher(nom);
	}

	@GetMapping("/{id}")
	@Operation(summary = "Consulter un ingrédient")
	public IngredientResponse trouver(@PathVariable Long id) {
		return ingredientService.trouver(id);
	}

}
