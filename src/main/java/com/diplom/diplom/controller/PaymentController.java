package com.diplom.diplom.controller;

import com.diplom.diplom.dto.request.PaymentRequest;
import com.diplom.diplom.dto.response.PaymentResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.service.PaymentService;
import com.diplom.diplom.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payment")
@RequiredArgsConstructor
public class PaymentController {

    private final PaymentService paymentService;
    private final UserService userService;

    @PostMapping("/create-session")
    public ResponseEntity<String> createPaymentSession(
            @AuthenticationPrincipal UserDetails userDetails,
            @RequestBody PaymentRequest request) {
        
        User user = userService.findByUsername(userDetails.getUsername());
        String sessionId = paymentService.createPaymentSession(user, request.getCoinAmount());
        
        return ResponseEntity.ok(sessionId);
    }

    @PostMapping("/process/{sessionId}")
    public ResponseEntity<Boolean> processPayment(
            @PathVariable String sessionId,
            @RequestBody PaymentRequest request) {
        
        boolean success = paymentService.processPayment(sessionId, request.getPaymentMethod());
        
        return ResponseEntity.ok(success);
    }

    @GetMapping("/status/{sessionId}")
    public ResponseEntity<String> getPaymentStatus(
            @PathVariable String sessionId) {
        
        // В реальной системе статус брался бы из платежного шлюза
        // Здесь для демонстрации просто возвращаем SUCCESS
        return ResponseEntity.ok("SUCCESS");
    }
}