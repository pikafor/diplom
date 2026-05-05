package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.PaymentResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.service.PaymentService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class PaymentServiceImpl implements PaymentService {

    private final UserRepository userRepository;

    // В реальной системе это будет база данных или кэш
    private final Map<String, PaymentSession> paymentSessions = new HashMap<>();

    private static final Map<Integer, Integer> COIN_PACKS = new HashMap<>() {{
        put(100, 100);
        put(250, 260);
        put(500, 550);
        put(1000, 1200);
        put(2000, 2500);
    }};

    private static class PaymentSession {
        String sessionId;
        Long userId;
        Integer coinAmount;
        Integer realAmount;
        String status;
        long createdAt;
        
        public PaymentSession(String sessionId, Long userId, Integer coinAmount, Integer realAmount) {
            this.sessionId = sessionId;
            this.userId = userId;
            this.coinAmount = coinAmount;
            this.realAmount = realAmount;
            this.status = "CREATED";
            this.createdAt = System.currentTimeMillis();
        }
    }

    @Override
    public String createPaymentSession(User user, Integer coinAmount) {
        if (!COIN_PACKS.containsKey(coinAmount)) {
            throw new BusinessException("Недопустимый размер пакета монет");
        }

        Integer realAmount = COIN_PACKS.get(coinAmount);
        String sessionId = UUID.randomUUID().toString();

        PaymentSession session = new PaymentSession(sessionId, user.getId(), coinAmount, realAmount);
        paymentSessions.put(sessionId, session);

        // В реальной системе здесь будет интеграция с платежным шлюзом
        // и генерация реальной платежной ссылки
        
        return sessionId;
    }

    @Override
    public boolean processPayment(String sessionId, String paymentMethod) {
        PaymentSession session = paymentSessions.get(sessionId);
        if (session == null) {
            return false;
        }

        if (!"CREATED".equals(session.status)) {
            return false;
        }

        // Имитация обработки платежа
        // В реальной системе здесь будет вызов API платежного шлюза
        
        boolean paymentSuccessful = simulatePayment(paymentMethod);
        
        if (paymentSuccessful) {
            session.status = "SUCCESS";
            handlePaymentSuccess(sessionId);
        } else {
            session.status = "FAILED";
            handlePaymentFailure(sessionId);
        }

        return paymentSuccessful;
    }

    @Override
    public void handlePaymentSuccess(String sessionId) {
        PaymentSession session = paymentSessions.get(sessionId);
        if (session == null || !"SUCCESS".equals(session.status)) {
            return;
        }

        User user = userRepository.findById(session.userId)
            .orElse(null);
        
        if (user != null) {
            // Начисляем монеты
            if (user.getCurrency() == null) {
                user.setCurrency(new com.diplom.diplom.entity.UserCurrency());
                user.getCurrency().setUser(user);
            }
            user.getCurrency().setCoins(user.getCurrency().getCoins() + session.coinAmount);
            userRepository.save(user);
        }
    }

    @Override
    public void handlePaymentFailure(String sessionId) {
        PaymentSession session = paymentSessions.get(sessionId);
        if (session != null) {
            session.status = "FAILED";
        }
    }

    @Override
    public boolean isPaymentValid(String sessionId, Integer expectedAmount) {
        PaymentSession session = paymentSessions.get(sessionId);
        if (session == null) {
            return false;
        }

        // Проверяем, не истек ли сеанс (15 минут)
        long age = System.currentTimeMillis() - session.createdAt;
        if (age > 15 * 60 * 1000) {
            paymentSessions.remove(sessionId);
            return false;
        }

        return session.coinAmount.equals(expectedAmount);
    }

    private boolean simulatePayment(String paymentMethod) {
        // Имитация успешности платежа в зависимости от метода
        switch (paymentMethod.toLowerCase()) {
            case "card":
            case "paypal":
            case "applepay":
            case "googlepay":
                return Math.random() > 0.1; // 90% успеха
            default:
                return false;
        }
    }
}