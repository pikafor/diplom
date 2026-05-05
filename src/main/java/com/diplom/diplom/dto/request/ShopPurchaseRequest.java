package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class ShopPurchaseRequest {
    private Long itemId;
    private String currency; // COINS or GEMS
}