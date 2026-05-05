package com.diplom.diplom.controller;

import com.diplom.diplom.dto.response.PetResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.PetService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/pet")
@RequiredArgsConstructor
@CrossOrigin(origins = "*")
public class PetController {

    private final PetService petService;
    private final UserService userService;

    @GetMapping
    public ResponseEntity<PetResponse> getPet(@AuthenticationPrincipal UserDetails userDetails) {
        User user = userService.findByUsername(userDetails.getUsername());
        return ResponseEntity.ok(petService.getPet(user));
    }

    @PostMapping("/interact")
    public ResponseEntity<Map<String, Object>> interact(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody Map<String, String> request) {
        User user = userService.findByUsername(userDetails.getUsername());
        String action = request.get("action");
        petService.interact(user, action);

        Map<String, Object> response = new HashMap<>();
        response.put("success", true);
        response.put("message", "Pet interaction successful");

        return ResponseEntity.ok(response);
    }
}