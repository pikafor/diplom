package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.CurrencyResponse;
import com.diplom.diplom.entity.Avatar;
import com.diplom.diplom.entity.ShopItem;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.repository.AvatarRepository;
import com.diplom.diplom.service.ShopService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
@Slf4j
public class ShopController {

    private final ShopService shopService;
    private final UserService userService;
    private final AvatarRepository avatarRepository;

    @GetMapping("/items")
    public ResponseEntity<List<ShopItem>> getAllItems() {
        return ResponseEntity.ok(shopService.getAllItems());
    }

    @GetMapping("/inventory")
    public ResponseEntity<List<Map<String, Object>>> getInventory(@AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        log.info("Getting inventory for user: {}", username);
        
        User user = userService.findByUsername(username);
        List<ShopItem> inventory = shopService.getUserInventory(user);
        log.info("Returning {} items for user {}", inventory.size(), username);

        // Получаем экипированные предметы
        Avatar avatar = avatarRepository.findByUser(user).orElse(null);
        if (avatar != null) {
            log.info("Avatar found for user {}. Equipped - Weapon: {}, Helmet: {}, Armor: {}, Accessory: {}", 
                username, 
                avatar.getEquippedWeapon(), 
                avatar.getEquippedHelmet(), 
                avatar.getEquippedArmor(), 
                avatar.getEquippedAccessory());
        } else {
            log.info("No avatar found for user {}", username);
        }

        List<Map<String, Object>> result = inventory.stream().map(item -> {
            Map<String, Object> map = new HashMap<>();
            map.put("id", item.getId());
            map.put("code", item.getCode());
            map.put("name", item.getName());
            map.put("description", item.getDescription());
            map.put("icon", item.getIcon());
            map.put("itemType", item.getItemType().name());

            // Проверяем, экипирован ли предмет
            boolean isEquipped = false;
            if (avatar != null) {
                String code = item.getCode();
                if (code.equals(avatar.getEquippedWeapon()) ||
                        code.equals(avatar.getEquippedHelmet()) ||
                        code.equals(avatar.getEquippedArmor()) ||
                        code.equals(avatar.getEquippedAccessory())) {
                    isEquipped = true;
                }
                // Проверяем equipment JSON
                String equipment = avatar.getEquipment();
                if (equipment != null && equipment.contains(code)) {
                    isEquipped = true;
                }
            }
            map.put("equipped", isEquipped);
            
            if (isEquipped) {
                log.info("Item {} is equipped for user {}", item.getCode(), username);
            }

            return map;
        }).collect(Collectors.toList());

        log.info("Sending {} inventory items to client", result.size());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/currency")
    public ResponseEntity<CurrencyResponse> getCurrency(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(shopService.getCurrency(user));
    }

    @PostMapping("/purchase")
    public ResponseEntity<Map<String, Object>> purchaseItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, Object> request) {
        User user = userService.findByUsername(userDetails.getUsername());

        Long itemId = ((Number) request.get("itemId")).longValue();
        String currency = (String) request.get("currency");

        shopService.purchaseItem(user, itemId, currency);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item purchased successfully");

        return ResponseEntity.ok(response);
    }
}