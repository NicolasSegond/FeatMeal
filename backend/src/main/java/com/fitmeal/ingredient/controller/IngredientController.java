package com.fitmeal.ingredient.controller;

import com.fitmeal.common.error.ApiError;
import com.fitmeal.ingredient.dto.CreerIngredientRequest;
import com.fitmeal.ingredient.dto.IngredientResponse;
import com.fitmeal.ingredient.dto.ModifierIngredientRequest;
import com.fitmeal.ingredient.service.IngredientService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/ingredients")
@RequiredArgsConstructor
@Tag(name = "Ingrédients", description = "Référentiel d'ingrédients et valeurs nutritionnelles")
public class IngredientController {

    private final IngredientService ingredientService;

    @GetMapping
    @Operation(
            summary = "Rechercher des ingrédients par nom",
            description =
                    "Sans tenir compte des majuscules ni des accents. Renvoie 50 résultats au maximum, triés par nom.")
    public List<IngredientResponse> rechercher(@RequestParam(defaultValue = "") String nom) {
        return ingredientService.rechercher(nom);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un ingrédient")
    @ApiResponse(responseCode = "200", description = "Ingrédient trouvé")
    @ApiResponse(
            responseCode = "404",
            description = "Ingrédient introuvable",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public IngredientResponse trouver(@PathVariable Long id) {
        return ingredientService.trouver(id);
    }

    @PostMapping
    @Operation(summary = "Créer un ingrédient", description = "L'ingrédient créé a toujours la source MANUEL.")
    @ApiResponse(responseCode = "201", description = "Ingrédient créé")
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Nom ou code-barres déjà utilisé",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<IngredientResponse> creer(@Valid @RequestBody CreerIngredientRequest requete) {
        var cree = ingredientService.creer(requete);
        var adresse = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(cree.id())
                .toUri();
        return ResponseEntity.created(adresse).body(cree);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Modifier un ingrédient",
            description = "Remplace toutes les données de l'ingrédient. Sa source (CIQUAL, OFF, MANUEL) ne change pas.")
    @ApiResponse(responseCode = "200", description = "Ingrédient modifié")
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Ingrédient introuvable",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Nom ou code-barres déjà utilisé par un autre ingrédient",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public IngredientResponse modifier(@PathVariable Long id, @Valid @RequestBody ModifierIngredientRequest requete) {
        return ingredientService.modifier(id, requete);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Supprimer un ingrédient")
    @ApiResponse(responseCode = "204", description = "Ingrédient supprimé")
    @ApiResponse(
            responseCode = "404",
            description = "Ingrédient introuvable",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(
            responseCode = "409",
            description = "Ingrédient encore utilisé (placard, recette…)",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public void supprimer(@PathVariable Long id) {
        ingredientService.supprimer(id);
    }
}
