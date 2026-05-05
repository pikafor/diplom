package com.diplom.diplom.dto.response;

import lombok.Data;

@Data
public class CraftingIngredientResponse {
    private Long itemId;
    private Integer requiredQuantity;
    private Boolean hasEnough;
}