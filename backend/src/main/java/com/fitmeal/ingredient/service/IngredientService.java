package com.fitmeal.ingredient.service;

import com.fitmeal.ingredient.dto.CreerIngredientRequest;
import com.fitmeal.ingredient.dto.IngredientResponse;
import com.fitmeal.ingredient.dto.ModifierIngredientRequest;
import com.fitmeal.ingredient.entity.Ingredient;
import com.fitmeal.ingredient.exception.IngredientEnDoubleException;
import com.fitmeal.ingredient.exception.IngredientIntrouvableException;
import com.fitmeal.ingredient.exception.IngredientUtiliseException;
import com.fitmeal.ingredient.mapper.IngredientMapper;
import com.fitmeal.ingredient.repository.IngredientRepository;
import java.util.List;
import java.util.Optional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Limit;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class IngredientService {

    static final int NB_MAX_RESULTATS = 50;

    private final IngredientRepository ingredientRepository;

    /** Vide tant qu'aucun domaine ne référence les ingrédients (arrivée de l'armoire avec US-03.1). */
    private final List<VerificateurUtilisationIngredient> verificateursUtilisation;

    public List<IngredientResponse> rechercher(String nom) {
        return ingredientRepository.rechercherParNom(nom.strip(), Limit.of(NB_MAX_RESULTATS)).stream()
                .map(IngredientMapper::toResponse)
                .toList();
    }

    public IngredientResponse trouver(Long id) {
        return IngredientMapper.toResponse(charger(id));
    }

    @Transactional
    public IngredientResponse creer(CreerIngredientRequest requete) {
        var ingredient = IngredientMapper.toNouvelIngredient(requete);
        if (ingredientRepository.existsByNomIgnoreCase(ingredient.getNom())) {
            throw IngredientEnDoubleException.parNom(ingredient.getNom());
        }
        if (ingredient.getCodeBarres() != null && ingredientRepository.existsByCodeBarres(ingredient.getCodeBarres())) {
            throw IngredientEnDoubleException.parCodeBarres(ingredient.getCodeBarres());
        }
        return IngredientMapper.toResponse(ingredientRepository.save(ingredient));
    }

    /**
     * Les vérifications d'unicité passent avant la modification de l'entité : sinon Hibernate enregistrerait le doublon
     * avant la requête de vérification, et l'index unique renverrait un message générique.
     */
    @Transactional
    public IngredientResponse modifier(Long id, ModifierIngredientRequest requete) {
        var ingredient = charger(id);
        var nom = Ingredient.normaliserNom(requete.nom());
        if (ingredientRepository.existsByNomIgnoreCaseAndIdNot(nom, id)) {
            throw IngredientEnDoubleException.parNom(nom);
        }
        if (requete.codeBarres() != null && ingredientRepository.existsByCodeBarresAndIdNot(requete.codeBarres(), id)) {
            throw IngredientEnDoubleException.parCodeBarres(requete.codeBarres());
        }
        IngredientMapper.appliquerModification(requete, ingredient);
        return IngredientMapper.toResponse(ingredient);
    }

    @Transactional
    public void supprimer(Long id) {
        var ingredient = charger(id);
        var utilisations = verificateursUtilisation.stream()
                .map(verificateur -> verificateur.utilisation(id))
                .flatMap(Optional::stream)
                .toList();
        if (!utilisations.isEmpty()) {
            throw new IngredientUtiliseException(ingredient.getNom(), utilisations);
        }
        ingredientRepository.delete(ingredient);
    }

    private Ingredient charger(Long id) {
        return ingredientRepository.findById(id).orElseThrow(() -> new IngredientIntrouvableException(id));
    }
}
