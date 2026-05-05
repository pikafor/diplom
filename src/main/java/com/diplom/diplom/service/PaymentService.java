package com.diplom.diplom.service;

import com.diplom.diplom.entity.User;

public interface PaymentService {
    
    String createPaymentSession(User user, Integer coinAmount);
    
    boolean processPayment(String sessionId, String paymentMethod);
    
    void handlePaymentSuccess(String sessionId);
    
    void handlePaymentFailure(String sessionId);
    
    boolean isPaymentValid(String sessionId, Integer expectedAmount);
}