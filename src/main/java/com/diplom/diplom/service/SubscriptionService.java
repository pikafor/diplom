package com.diplom.diplom.service;

import com.diplom.diplom.dto.response.SubscriptionResponse;
import com.diplom.diplom.entity.User;

public interface SubscriptionService {
    
    SubscriptionResponse subscribe(User user, String subscriptionType, boolean autoRenew);
    
    SubscriptionResponse getSubscriptionStatus(User user);
    
    SubscriptionResponse renewSubscription(User user);
    
    void cancelSubscription(User user);
    
    void processExpiredSubscriptions();
}