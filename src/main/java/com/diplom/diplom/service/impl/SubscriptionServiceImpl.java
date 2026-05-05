package com.diplom.diplom.service.impl;

import com.diplom.diplom.dto.response.SubscriptionResponse;
import com.diplom.diplom.entity.User;
import com.diplom.diplom.entity.UserSubscription;
import com.diplom.diplom.exception.BusinessException;
import com.diplom.diplom.repository.UserRepository;
import com.diplom.diplom.repository.UserSubscriptionRepository;
import com.diplom.diplom.service.SubscriptionService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SubscriptionServiceImpl implements SubscriptionService {

    private final UserSubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;

    private static final int PREMIUM_DURATION_DAYS = 30;
    private static final int VIP_DURATION_DAYS = 30;

    private static final int PREMIUM_COINS_PRICE = 100;
    private static final int VIP_COINS_PRICE = 300;

    @Override
    public SubscriptionResponse subscribe(User user, String subscriptionType, boolean autoRenew) {
        UserSubscription.SubscriptionType type;
        int durationDays;
        int price;
        
        switch (subscriptionType.toUpperCase()) {
            case "PREMIUM":
                type = UserSubscription.SubscriptionType.PREMIUM;
                durationDays = PREMIUM_DURATION_DAYS;
                price = PREMIUM_COINS_PRICE;
                break;
            case "VIP":
                type = UserSubscription.SubscriptionType.VIP;
                durationDays = VIP_DURATION_DAYS;
                price = VIP_COINS_PRICE;
                break;
            default:
                throw new BusinessException("Неподдерживаемый тип подписки");
        }
        
        // Проверяем текущую подписку
        UserSubscription currentSubscription = subscriptionRepository.findByUserAndType(
            user.getId(), type, UserSubscription.Status.ACTIVE)
            .orElse(null);
        
        // Проверяем баланс
        if (user.getCurrency() == null || user.getCurrency().getCoins() < price) {
            throw new BusinessException("Недостаточно монет для подписки");
        }
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime endDate = now.plusDays(durationDays);
        
        if (currentSubscription != null) {
            // Продлеваем существующую подписку
            if (currentSubscription.getEndDate().isAfter(now)) {
                endDate = currentSubscription.getEndDate().plusDays(durationDays);
            }
            currentSubscription.setEndDate(endDate);
            currentSubscription.setRenewalEnabled(autoRenew);
            subscriptionRepository.save(currentSubscription);
        } else {
            // Создаем новую подписку
            UserSubscription subscription = new UserSubscription();
            subscription.setUserId(user.getId());
            subscription.setType(type);
            subscription.setStartDate(now);
            subscription.setEndDate(endDate);
            subscription.setStatus(UserSubscription.Status.ACTIVE);
            subscription.setRenewalEnabled(autoRenew);
            subscriptionRepository.save(subscription);
        }
        
        // Снимаем деньги
        user.getCurrency().setCoins(user.getCurrency().getCoins() - price);
        userRepository.save(user);
        
        // Обновляем статус пользователя
        updateUserPremiumStatus(user);
        
        return getSubscriptionStatus(user);
    }

    @Override
    public SubscriptionResponse getSubscriptionStatus(User user) {
        UserSubscription activeSubscription = subscriptionRepository.findByUserIdAndStatus(
            user.getId(), UserSubscription.Status.ACTIVE)
            .orElse(null);
        
        SubscriptionResponse response = new SubscriptionResponse();
        
        if (activeSubscription != null) {
            response.setType(activeSubscription.getType().name());
            response.setStartDate(activeSubscription.getStartDate());
            response.setEndDate(activeSubscription.getEndDate());
            response.setStatus(activeSubscription.getStatus().name());
            response.setAutoRenew(activeSubscription.getRenewalEnabled());
            
            // Проверяем, активны ли преимущества
            LocalDateTime now = LocalDateTime.now();
            response.setIsPremiumBenefitsActive(now.isBefore(activeSubscription.getEndDate()));
        } else {
            response.setType("BASIC");
            response.setStatus("INACTIVE");
            response.setIsPremiumBenefitsActive(false);
        }
        
        return response;
    }

    @Override
    public SubscriptionResponse renewSubscription(User user) {
        UserSubscription activeSubscription = subscriptionRepository.findByUserIdAndStatus(
            user.getId(), UserSubscription.Status.ACTIVE)
            .orElseThrow(() -> new BusinessException("Нет активной подписки для продления"));
        
        if (!activeSubscription.getRenewalEnabled()) {
            throw new BusinessException("Автоматическое продление отключено");
        }
        
        int price;
        switch (activeSubscription.getType()) {
            case PREMIUM:
                price = PREMIUM_COINS_PRICE;
                break;
            case VIP:
                price = VIP_COINS_PRICE;
                break;
            default:
                throw new BusinessException("Неподдерживаемый тип подписки");
        }
        
        // Проверяем баланс
        if (user.getCurrency() == null || user.getCurrency().getCoins() < price) {
            // Отключаем автопродление при нехватке средств
            activeSubscription.setRenewalEnabled(false);
            subscriptionRepository.save(activeSubscription);
            throw new BusinessException("Недостаточно монет для продления подписки. Автоматическое продление отключено.");
        }
        
        // Продлеваем подписку
        LocalDateTime endDate = activeSubscription.getEndDate().plusDays(PREMIUM_DURATION_DAYS);
        activeSubscription.setEndDate(endDate);
        subscriptionRepository.save(activeSubscription);
        
        // Снимаем деньги
        user.getCurrency().setCoins(user.getCurrency().getCoins() - price);
        userRepository.save(user);
        
        return getSubscriptionStatus(user);
    }

    @Override
    public void cancelSubscription(User user) {
        UserSubscription activeSubscription = subscriptionRepository.findByUserIdAndStatus(
            user.getId(), UserSubscription.Status.ACTIVE)
            .orElseThrow(() -> new BusinessException("Нет активной подписки"));
        
        activeSubscription.setStatus(UserSubscription.Status.CANCELLED);
        subscriptionRepository.save(activeSubscription);
        
        // Обновляем статус пользователя
        updateUserPremiumStatus(user);
    }

    @Override
    public void processExpiredSubscriptions() {
        LocalDateTime now = LocalDateTime.now();
        List<UserSubscription> expiredSubscriptions = subscriptionRepository.findExpiredSubscriptions(
            UserSubscription.Status.ACTIVE, now);
        
        for (UserSubscription subscription : expiredSubscriptions) {
            User user = userRepository.findById(subscription.getUserId())
                .orElse(null);
            
            if (user != null) {
                subscription.setStatus(UserSubscription.Status.EXPIRED);
                subscriptionRepository.save(subscription);
                
                // Обновляем статус пользователя
                updateUserPremiumStatus(user);
            }
        }
    }
    
    private void updateUserPremiumStatus(User user) {
        UserSubscription activeSubscription = subscriptionRepository.findByUserIdAndStatus(
            user.getId(), UserSubscription.Status.ACTIVE)
            .orElse(null);
        
        boolean isPremium = activeSubscription != null && 
                          activeSubscription.getType() != UserSubscription.SubscriptionType.BASIC &&
                          LocalDateTime.now().isBefore(activeSubscription.getEndDate());
        
        user.setIsPremium(isPremium);
        userRepository.save(user);
    }
}