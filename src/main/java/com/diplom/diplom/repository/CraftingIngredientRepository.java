package com.diplom.diplom.repository;

import com.diplom.diplom.entity.CraftingIngredient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CraftingIngredientRepository extends JpaRepository<CraftingIngredient, Long> {
    
    List<CraftingIngredient> findByRecipeId(Long recipeId);
}