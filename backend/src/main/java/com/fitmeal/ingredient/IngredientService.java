package com.fitmeal.ingredient;

import com.fitmeal.common.error.ConflictException;
import com.fitmeal.common.error.ResourceNotFoundException;
import java.util.List;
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

    public List<IngredientResponse> rechercher(String nom) {
        return ingredientRepository.rechercherParNom(nom.strip(), Limit.of(NB_MAX_RESULTATS)).stream()
                .map(IngredientResponse::from)
                .toList();
    }

    public IngredientResponse trouver(Long id) {
        return ingredientRepository
                .findById(id)
                .map(IngredientResponse::from)
                .orElseThrow(() -> new ResourceNotFoundException("Ingrédient introuvable : " + id));
    }

    @Transactional
    public IngredientResponse creer(IngredientRequest requete) {
        var ingredient = requete.toNewEntity();
        if (ingredientRepository.existsByNomIgnoreCase(ingredient.getNom())) {
            throw new ConflictException("Un ingrédient porte déjà ce nom : " + ingredient.getNom());
        }
        if (ingredient.getCodeBarres() != null && ingredientRepository.existsByCodeBarres(ingredient.getCodeBarres())) {
            throw new ConflictException("Un ingrédient porte déjà ce code-barres : " + ingredient.getCodeBarres());
        }
        return IngredientResponse.from(ingredientRepository.save(ingredient));
    }
}
