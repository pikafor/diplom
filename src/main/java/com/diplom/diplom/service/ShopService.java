package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.CurrencyResponse;
import com.diplom.diplom.dto.response.InventoryItemResponse;
import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import java.util.List;
import java.util.Map;

public interface ShopService {

    List<ShopItem> getAllItems();

    List<ShopItem> getItemsByType(String itemType);

    CurrencyResponse getCurrency(User user);

    void purchaseItem(User user, Long itemId, String currencyType);

    List<ShopItem> getUserInventory(User user);
    
    // Новые расширенные методы
    List<InventoryItemResponse> getDetailedInventory(User user);
    
    InventoryItemResponse getItemDetails(User user, String itemCode);
    
    void sellItem(User user, String itemCode);
    
    Map<String, Integer> getInventoryStats(User user);
    
    List<ShopItem> getItemsByRarity(String rarity);
    
    List<ShopItem> getRecommendedItems(User user);
}