package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.CraftingIngredientResponse;
import com.diplom.diplom.dto.response.CraftingRecipeResponse;
import com.diplom.diplom.entity.*;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.*;
import com.diplom.diplom.service.CraftingService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Transactional
public class CraftingServiceImpl implements CraftingService {

    private final CraftingRecipeRepository recipeRepository;
    private final CraftingIngredientRepository ingredientRepository;
    private final ShopItemRepository itemRepository;
    private final UserInventoryRepository inventoryRepository;
    private final UserRepository userRepository;

    @Override
    public List<CraftingRecipeResponse> getAvailableRecipes(User user) {
        List<CraftingRecipe> recipes = recipeRepository.findByRequiredLevelLessThanEqualOrderByResultQuantityDesc(user.getLevel());
        
        return recipes.stream()
            .map(recipe -> mapToResponse(recipe, user))
            .collect(Collectors.toList());
    }

    @Override
    public CraftingRecipeResponse craftItem(User user, Long recipeId) {
        CraftingRecipe recipe = recipeRepository.findById(recipeId)
            .orElseThrow(() -> new BusinessException("Рецепт не найден"));
        
        if (user.getLevel() < recipe.getRequiredLevel()) {
            throw new BusinessException("Ваш уровень слишком низок для этого крафта");
        }
        
        // Проверяем ингредиенты
        List<CraftingIngredient> ingredients = ingredientRepository.findByRecipeId(recipeId);
        for (CraftingIngredient ingredient : ingredients) {
            ShopItem item = itemRepository.findById(ingredient.getItemId())
                .orElseThrow(() -> new BusinessException("Предмет не найден"));
            
            // Проверяем количество в инвентаре
            UserInventory userInventory = inventoryRepository.findByUserIdAndItemId(user.getId(), item.getId())
                .orElse(new UserInventory());
            
            if (userInventory.getQuantity() < ingredient.getRequiredQuantity()) {
                throw new BusinessException("Недостаточно " + item.getName() + " для крафта");
            }
        }
        
        // Удаляем ингредиенты
        for (CraftingIngredient ingredient : ingredients) {
            UserInventory userInventory = inventoryRepository.findByUserIdAndItemId(user.getId(), ingredient.getItemId())
                .orElseThrow(() -> new BusinessException("Инвентарь не найден"));
            
            userInventory.setQuantity(userInventory.getQuantity() - ingredient.getRequiredQuantity());
            if (userInventory.getQuantity() <= 0) {
                inventoryRepository.delete(userInventory);
            } else {
                inventoryRepository.save(userInventory);
            }
        }
        
        // Добавляем результат
        UserInventory resultInventory = inventoryRepository.findByUserIdAndItemId(user.getId(), recipe.getResultItemId())
            .orElse(new UserInventory());
        resultInventory.setUser(user);
        resultInventory.setItem(itemRepository.findById(recipe.getResultItemId())
            .orElseThrow(() -> new BusinessException("Результат не найден")));
        resultInventory.setQuantity(resultInventory.getQuantity() + recipe.getResultQuantity());
        inventoryRepository.save(resultInventory);
        
        // Добавляем опыт
        user.setXp(user.getXp() + recipe.getExperienceReward());
        user.setTotalXp(user.getTotalXp() + recipe.getExperienceReward());
        userRepository.save(user);
        
        // Возвращаем обновленный рецепт
        return mapToResponse(recipe, user);
    }

    @Override
    public boolean canCraft(User user, CraftingRecipe recipe) {
        if (user.getLevel() < recipe.getRequiredLevel()) {
            return false;
        }
        
        List<CraftingIngredient> ingredients = ingredientRepository.findByRecipeId(recipe.getId());
        for (CraftingIngredient ingredient : ingredients) {
            UserInventory userInventory = inventoryRepository.findByUserIdAndItemId(user.getId(), ingredient.getItemId())
                .orElse(new UserInventory());
            
            if (userInventory.getQuantity() < ingredient.getRequiredQuantity()) {
                return false;
            }
        }
        
        return true;
    }

    @Override
    public CraftingRecipeResponse getRecipeDetails(Long recipeId) {
        CraftingRecipe recipe = recipeRepository.findById(recipeId)
            .orElseThrow(() -> new BusinessException("Рецепт не найден"));
        
        return mapToResponse(recipe, null);
    }
    
    private CraftingRecipeResponse mapToResponse(CraftingRecipe recipe, User user) {
        CraftingRecipeResponse response = new CraftingRecipeResponse();
        response.setId(recipe.getId());
        response.setName(recipe.getName());
        response.setDescription(recipe.getDescription());
        response.setResultItemId(recipe.getResultItemId());
        response.setResultQuantity(recipe.getResultQuantity());
        response.setRequiredLevel(recipe.getRequiredLevel());
        response.setExperienceReward(recipe.getExperienceReward());
        
        // Получаем ингредиенты
        List<CraftingIngredient> ingredients = ingredientRepository.findByRecipeId(recipe.getId());
        List<CraftingIngredientResponse> ingredientResponses = ingredients.stream()
            .map(ingredient -> {
                CraftingIngredientResponse ingrResponse = new CraftingIngredientResponse();
                ingrResponse.setItemId(ingredient.getItemId());
                ingrResponse.setRequiredQuantity(ingredient.getRequiredQuantity());
                
                // Если пользователь передан, проверяем наличие
                if (user != null) {
                    ShopItem item = itemRepository.findById(ingredient.getItemId())
                        .orElseThrow(() -> new BusinessException("Предмет не найден"));
                    UserInventory userInventory = inventoryRepository.findByUserIdAndItemId(user.getId(), item.getId())
                        .orElse(new UserInventory());
                    ingrResponse.setHasEnough(userInventory.getQuantity() >= ingredient.getRequiredQuantity());
                }
                
                return ingrResponse;
            })
            .collect(Collectors.toList());
        
        response.setIngredients(ingredientResponses);
        
        // Проверяем возможность крафта
        response.setCanCraft(user != null && canCraft(user, recipe));
        
        return response;
    }
}