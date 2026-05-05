package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.CraftingRequest;
import com.diplom.diplom.dto.response.CraftingRecipeResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.CraftingService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/crafting")
@RequiredArgsConstructor
public class CraftingController {

    private final CraftingService craftingService;
    private final UserService userService;

    @GetMapping("/recipes")
    public ResponseEntity<List<CraftingRecipeResponse>> getAvailableRecipes(
            @AuthenticationPrincipal UserDetails userDetails) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        List<CraftingRecipeResponse> responses = craftingService.getAvailableRecipes(user);
        
        return ResponseEntity.ok(responses);
    }

    @PostMapping("/craft")
    public ResponseEntity<CraftingRecipeResponse> craftItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody CraftingRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        CraftingRecipeResponse response = craftingService.craftItem(user, request.getRecipeId());
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/recipe/{recipeId}")
    public ResponseEntity<CraftingRecipeResponse> getRecipeDetails(
            @PathVariable Long recipeId) {
        
        CraftingRecipeResponse response = craftingService.getRecipeDetails(recipeId);
        
        return ResponseEntity.ok(response);
    }
}