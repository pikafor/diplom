package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.CurrencyResponse;
import com.diplom.diplom.dto.response.InventoryItemResponse;
import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserCurrency;
import com.diplom.diplom.entity.UserInventory;
import com.diplom.diplom.repository.ShopItemRepository;
import com.diplom.diplom.repository.UserCurrencyRepository;
import com.diplom.diplom.repository.UserInventoryRepository;
import com.diplom.diplom.service.ShopService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ShopServiceImpl implements ShopService {

    private final ShopItemRepository shopItemRepository;
    private final UserCurrencyRepository userCurrencyRepository;
    private final UserInventoryRepository userInventoryRepository;

    @Override
    @Transactional(readOnly = true)
    public List<ShopItem> getAllItems() {
        return shopItemRepository.findAll();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopItem> getItemsByType(String itemType) {
        try {
            ShopItem.ItemType type = ShopItem.ItemType.valueOf(itemType.toUpperCase());
            return shopItemRepository.findByItemType(type);
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid item type: " + itemType);
        }
    }

    @Override
    @Transactional(readOnly = true)
    public CurrencyResponse getCurrency(User user) {
        UserCurrency currency = userCurrencyRepository.findByUser(user)
                .orElseGet(() -> {
                    UserCurrency newCurrency = new UserCurrency();
                    newCurrency.setUser(user);
                    newCurrency.setCoins(0);
                    newCurrency.setGems(0);
                    newCurrency.setTotalCoinsEarned(0);
                    newCurrency.setTotalGemsEarned(0);
                    return userCurrencyRepository.save(newCurrency);
                });

        return CurrencyResponse.builder()
                .coins(currency.getCoins())
                .gems(currency.getGems())
                .totalCoinsEarned(currency.getTotalCoinsEarned())
                .totalGemsEarned(currency.getTotalGemsEarned())
                .build();
    }

    @Override
    @Transactional
    public void purchaseItem(User user, Long itemId, String currencyType) {
        ShopItem item = shopItemRepository.findById(itemId)
                .orElseThrow(() -> new RuntimeException("Item not found"));

        UserCurrency currency = userCurrencyRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Currency not found"));

        boolean alreadyOwned = userInventoryRepository.existsByUserAndItem(user, item);
        if (alreadyOwned) {
            throw new RuntimeException("Item already owned");
        }

        if ("COINS".equalsIgnoreCase(currencyType)) {
            if (currency.getCoins() < item.getPriceCoins()) {
                throw new RuntimeException("Not enough coins");
            }
            currency.setCoins(currency.getCoins() - item.getPriceCoins());
        } else if ("GEMS".equalsIgnoreCase(currencyType)) {
            if (currency.getGems() < item.getPriceGems()) {
                throw new RuntimeException("Not enough gems");
            }
            currency.setGems(currency.getGems() - item.getPriceGems());
        } else {
            throw new RuntimeException("Invalid currency type");
        }

        userCurrencyRepository.save(currency);

        UserInventory inventory = new UserInventory();
        inventory.setUser(user);
        inventory.setItem(item);
        inventory.setIsEquipped(false);
        userInventoryRepository.save(inventory);

        log.info("User {} purchased item: {} for {}", user.getUsername(), item.getName(), currencyType);
    }

    @Override
    @Transactional(readOnly = true)
    public List<ShopItem> getUserInventory(User user) {
        List<UserInventory> userInventoryList = userInventoryRepository.findByUser(user);
        log.info("User {} has {} items in inventory", user.getUsername(), userInventoryList.size());
        
        for (UserInventory ui : userInventoryList) {
            log.info("  - Item: {} ({})", ui.getItem().getName(), ui.getItem().getCode());
        }
        
        return userInventoryList.stream()
                .map(UserInventory::getItem)
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<InventoryItemResponse> getDetailedInventory(User user) {
        List<UserInventory> userInventoryList = userInventoryRepository.findByUser(user);
        
        return userInventoryList.stream()
                .map(ui -> {
                    ShopItem item = ui.getItem();
                    return InventoryItemResponse.builder()
                            .id(item.getId())
                            .code(item.getCode())
                            .name(item.getName())
                            .description(item.getDescription())
                            .icon(item.getIcon())
                            .previewImage(item.getPreviewImage())
                            .itemType(item.getItemType().name())
                            .rarity(InventoryItemResponse.Rarity.valueOf(item.getRarity().name()))
                            .priceCoins(item.getPriceCoins())
                            .priceGems(item.getPriceGems())
                            .isEquipped(ui.getIsEquipped())
                            .inventoryCount(1)
                            .build();
                })
                .collect(Collectors.toList());
    }
    
    @Override
    @Transactional(readOnly = true)
    public InventoryItemResponse getItemDetails(User user, String itemCode) {
        UserInventory userInventory = userInventoryRepository.findByUserAndItemCode(user, itemCode)
                .orElseThrow(() -> new RuntimeException("Item not found in inventory"));
        
        ShopItem item = userInventory.getItem();
        
        // Парсим metadata JSON для характеристик
        Map<String, Object> stats = new HashMap<>();
        if (item.getMetadata() != null && !item.getMetadata().isEmpty()) {
            // TODO: Распарсить JSON metadata
            stats.put("bonusXp", item.getBonusXp());
            stats.put("bonusCoins", item.getBonusCoins());
        }
        
        return InventoryItemResponse.builder()
                .id(item.getId())
                .code(item.getCode())
                .name(item.getName())
                .description(item.getDescription())
                .icon(item.getIcon())
                .previewImage(item.getPreviewImage())
                .itemType(item.getItemType().name())
                .rarity(InventoryItemResponse.Rarity.valueOf(item.getRarity().name()))
                .priceCoins(item.getPriceCoins())
                .priceGems(item.getPriceGems())
                .isEquipped(userInventory.getIsEquipped())
                .stats(stats)
                .build();
    }
    
    @Override
    @Transactional
    public void sellItem(User user, String itemCode) {
        UserInventory userInventory = userInventoryRepository.findByUserAndItemCode(user, itemCode)
                .orElseThrow(() -> new RuntimeException("Item not found in inventory"));
        
        ShopItem item = userInventory.getItem();
        
        // Нельзя продать экипированный предмет
        if (userInventory.getIsEquipped()) {
            throw new RuntimeException("Cannot sell equipped item");
        }
        
        // Возвращаем 50% от стоимости
        UserCurrency currency = userCurrencyRepository.findByUser(user)
                .orElseThrow(() -> new RuntimeException("Currency not found"));
        
        if (item.getPriceCoins() > 0) {
            int sellPrice = item.getPriceCoins() / 2;
            currency.setCoins(currency.getCoins() + sellPrice);
            log.info("User {} sold item {} for {} coins", user.getUsername(), item.getName(), sellPrice);
        }
        
        if (item.getPriceGems() > 0) {
            int sellPrice = item.getPriceGems() / 2;
            currency.setGems(currency.getGems() + sellPrice);
            log.info("User {} sold item {} for {} gems", user.getUsername(), item.getName(), sellPrice);
        }
        
        userCurrencyRepository.save(currency);
        userInventoryRepository.delete(userInventory);
    }
    
    @Override
    @Transactional(readOnly = true)
    public Map<String, Integer> getInventoryStats(User user) {
        List<UserInventory> userInventoryList = userInventoryRepository.findByUser(user);
        
        Map<String, Integer> stats = new HashMap<>();
        stats.put("totalItems", userInventoryList.size());
        stats.put("equippedItems", (int) userInventoryList.stream().filter(UserInventory::getIsEquipped).count());
        stats.put("weapons", (int) userInventoryList.stream().filter(ui -> ui.getItem().getItemType() == ShopItem.ItemType.WEAPON).count());
        stats.put("armor", (int) userInventoryList.stream().filter(ui -> ui.getItem().getItemType() == ShopItem.ItemType.ARMOR).count());
        stats.put("accessories", (int) userInventoryList.stream().filter(ui -> ui.getItem().getItemType() == ShopItem.ItemType.ACCESSORY).count());
        
        return stats;
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ShopItem> getItemsByRarity(String rarity) {
        try {
            ShopItem.Rarity rarityEnum = ShopItem.Rarity.valueOf(rarity.toUpperCase());
            return shopItemRepository.findAll().stream()
                    .filter(item -> item.getRarity() == rarityEnum)
                    .collect(Collectors.toList());
        } catch (IllegalArgumentException e) {
            throw new RuntimeException("Invalid rarity: " + rarity);
        }
    }
    
    @Override
    @Transactional(readOnly = true)
    public List<ShopItem> getRecommendedItems(User user) {
        // Рекомендации на основе текущего уровня пользователя
        int userLevel = user.getLevel();
        
        return shopItemRepository.findAll().stream()
                .filter(item -> item.getLevelRequirement() <= userLevel + 2)
                .sorted(Comparator.comparing(ShopItem::getLevelRequirement))
                .limit(10)
                .collect(Collectors.toList());
    }
}