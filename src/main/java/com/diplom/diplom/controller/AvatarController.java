package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.AvatarResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.AvatarService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/avatar")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class AvatarController {

    private final AvatarService avatarService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<AvatarResponse> getAvatar(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(avatarService.getAvatar(user));
    }

    @PostMapping("/equip")
    public ResponseEntity<Map<String, Object>> equipItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        User user = userService.findByUsername(userDetails.getUsername());
        String itemCode = request.get("itemCode");
        avatarService.equipItem(user, itemCode);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item equipped successfully");

        return ResponseEntity.ok(response);
    }

    @PostMapping("/unequip")
    public ResponseEntity<Map<String, Object>> unequipItem(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        User user = userService.findByUsername(userDetails.getUsername());
        String itemCode = request.get("itemCode");
        avatarService.unequipItem(user, itemCode);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Item unequipped successfully");

        return ResponseEntity.ok(response);
    }

    @PutMapping("/customize")
    public ResponseEntity<Map<String, Object>> customize(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestParam String skinColor,
            @RequestParam String hairStyle,
            @RequestParam String hairColor) {
        User user = userService.findByUsername(userDetails.getUsername());
        avatarService.customize(user, skinColor, hairStyle, hairColor);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Avatar customized successfully");

        return ResponseEntity.ok(response);
    }
}