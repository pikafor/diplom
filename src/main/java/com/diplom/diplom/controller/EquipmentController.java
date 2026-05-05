package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.EquipmentPresetRequest;
import com.diplom.diplom.dto.response.EquipmentPresetResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.EquipmentPresetService;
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
@RequestMapping("/api/equipment")
@RequiredArgsConstructor
@Slf4j
public class EquipmentController {
    
    private final EquipmentPresetService presetService;
    private final UserService userService;
    
    @PostMapping("/presets")
    public ResponseEntity<EquipmentPresetResponse> createPreset(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody EquipmentPresetRequest request) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        EquipmentPresetResponse response = presetService.createPreset(user, request);
        log.info("Created preset '{}' for user {}", response.getName(), username);
        
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/presets")
    public ResponseEntity<List<EquipmentPresetResponse>> getAllPresets(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        List<EquipmentPresetResponse> presets = presetService.getAllPresets(user);
        return ResponseEntity.ok(presets);
    }
    
    @GetMapping("/presets/active")
    public ResponseEntity<EquipmentPresetResponse> getActivePreset(
            @AuthenticationPrincipal UserDetails userDetails) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        EquipmentPresetResponse activePreset = presetService.getActivePreset(user);
        if (activePreset == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(activePreset);
    }
    
    @PostMapping("/presets/{id}/activate")
    public ResponseEntity<Map<String, Object>> activatePreset(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        presetService.activatePreset(user, id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Preset activated successfully");
        
        return ResponseEntity.ok(response);
    }
    
    @DeleteMapping("/presets/{id}")
    public ResponseEntity<Map<String, Object>> deletePreset(
            @AuthenticationPrincipal UserDetails userDetails,
            @PathVariable Long id) {
        String username = userDetails.getUsername();
        User user = userService.findByUsername(username);
        
        presetService.deletePreset(user, id);
        
        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Preset deleted successfully");
        
        return ResponseEntity.ok(response);
    }
}
