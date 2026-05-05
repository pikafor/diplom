package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.CraftingRecipeResponse;
import com.diplom.diplom.entity.CraftingRecipe;
import com.diplom.diplom.entity.User;

import java.util.List;

public interface CraftingService {
    
    List<CraftingRecipeResponse> getAvailableRecipes(User user);
    
    CraftingRecipeResponse craftItem(User user, Long recipeId);
    
    boolean canCraft(User user, CraftingRecipe recipe);
    
    CraftingRecipeResponse getRecipeDetails(Long recipeId);
}