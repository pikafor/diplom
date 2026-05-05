package com.diplom.diplom.dto.response;

import lombok.Data;

import java.util.List;

@Data
public class CraftingRecipeResponse {
    private Long id;
    private String name;
    private String description;
    private Long resultItemId;
    private Integer resultQuantity;
    private Integer requiredLevel;
    private Integer experienceReward;
    private List<CraftingIngredientResponse> ingredients;
    private Boolean canCraft;
}