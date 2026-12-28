package com.fitmeal.armoire.controller;

import com.fitmeal.armoire.dto.AjouterProduitArmoireRequest;
import com.fitmeal.armoire.dto.ProduitArmoireResponse;
import com.fitmeal.armoire.service.ArmoireService;
import com.fitmeal.common.error.ApiError;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

@RestController
@RequestMapping("/api/armoire")
@RequiredArgsConstructor
@Tag(name = "Armoire", description = "Stock d'ingrédients disponibles à la maison")
public class ArmoireController {

    private final ArmoireService armoireService;

    @PostMapping
    @Operation(
            summary = "Ajouter un produit à l'armoire",
            description = "Si l'armoire contient déjà cet ingrédient avec la même date de péremption, la quantité "
                    + "s'ajoute à ce lot (200) ; sinon une nouvelle ligne est créée (201).")
    @ApiResponse(responseCode = "201", description = "Nouvelle ligne créée")
    @ApiResponse(responseCode = "200", description = "Quantité ajoutée au lot existant")
    @ApiResponse(
            responseCode = "400",
            description = "Données invalides (quantité non positive, date de péremption passée…)",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    @ApiResponse(
            responseCode = "404",
            description = "Ingrédient introuvable",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ResponseEntity<ProduitArmoireResponse> ajouter(@Valid @RequestBody AjouterProduitArmoireRequest requete) {
        var ajout = armoireService.ajouter(requete);
        if (!ajout.nouvelleLigne()) {
            return ResponseEntity.ok(ajout.produit());
        }
        var adresse = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(ajout.produit().id())
                .toUri();
        return ResponseEntity.created(adresse).body(ajout.produit());
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulter un produit de l'armoire")
    @ApiResponse(responseCode = "200", description = "Produit trouvé")
    @ApiResponse(
            responseCode = "404",
            description = "Produit introuvable dans l'armoire de l'utilisateur",
            content = @Content(schema = @Schema(implementation = ApiError.class)))
    public ProduitArmoireResponse trouver(@PathVariable Long id) {
        return armoireService.trouver(id);
    }
}
