package com.diplom.diplom.repository;

import com.diplom.diplom.entity.CraftingRecipe;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CraftingRecipeRepository extends JpaRepository<CraftingRecipe, Long> {
    
    List<CraftingRecipe> findByRequiredLevelLessThanEqualOrderByResultQuantityDesc(int level);
    
    List<CraftingRecipe> findByResultItemId(Long itemId);
}