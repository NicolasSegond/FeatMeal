package com.fitmeal.ingredient.service;

import com.fitmeal.ingredient.dto.CreerIngredientRequest;
import com.fitmeal.ingredient.dto.IngredientResponse;
import com.fitmeal.ingredient.exception.IngredientEnDoubleException;
import com.fitmeal.ingredient.exception.IngredientIntrouvableException;
import com.fitmeal.ingredient.mapper.IngredientMapper;
import com.fitmeal.ingredient.repository.IngredientRepository;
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
                .map(IngredientMapper::toResponse)
                .toList();
    }

    public IngredientResponse trouver(Long id) {
        return ingredientRepository
                .findById(id)
                .map(IngredientMapper::toResponse)
                .orElseThrow(() -> new IngredientIntrouvableException(id));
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
}
