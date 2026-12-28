package com.fitmeal.armoire.repository;

import com.fitmeal.armoire.entity.ProduitArmoire;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ProduitArmoireRepository extends JpaRepository<ProduitArmoire, Long> {

    Optional<ProduitArmoire> findByUserIdAndIngredientIdAndDatePeremption(
            Long userId, Long ingredientId, LocalDate datePeremption);

    /** Un utilisateur ne voit que ses propres produits. */
    Optional<ProduitArmoire> findByIdAndUserId(Long id, Long userId);

    /** Dans l'armoire de n'importe quel utilisateur : le référentiel d'ingrédients est partagé. */
    boolean existsByIngredientId(Long ingredientId);
}
