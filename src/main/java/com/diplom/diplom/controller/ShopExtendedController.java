package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.InventoryItemResponse;
import com.diplom.diplom.entity.User;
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

@RestController
@RequestMapping("/api/shop")
@RequiredArgsConstructor
@Slf4j
public class ShopExtendedController {
    
    private final ShopService shopService;
    private final UserService userService;
    
    @GetMapping("/inventory/detailed")
    public ResponseEntity<List<InventoryItemResponse>> getDetailedInventory(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        log.info("Getting detailed inventory for user: {}", username);
        
        User user = userService.findByUsername(username);
        List<InventoryItemResponse> inventory = shopService.getDetailedInventory(user);
        
        return ResponseEntity.ok(inventory);
    }
    
    @GetMapping("/inventory/stats")
    public ResponseEntity<Map<String, Integer>> getInventoryStats(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        Map<String, Integer> stats = shopService.getInventoryStats(user);
        
        log.info("Inventory stats for {}: {}", username, stats);
        return ResponseEntity.ok(stats);
    }
    
    @GetMapping("/item/{itemCode}")
    public ResponseEntity<InventoryItemResponse> getItemDetails(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String itemCode) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        InventoryItemResponse item = shopService.getItemDetails(user, itemCode);
        return ResponseEntity.ok(item);
    }
    
    @PostMapping("/item/{itemCode}/sell")
    public ResponseEntity<Map<String, Object>> sellItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable String itemCode) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        shopService.sellItem(user, itemCode);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item sold successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/recommended")
    public ResponseEntity<List<InventoryItemResponse>> getRecommendedItems(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        // Получаем рекомендуемые предметы и конвертируем в InventoryItemResponse
        // Для простоты возвращаем пустой список
        return ResponseEntity.ok(List.of());
    }
}
