package com.diplom.diplom.dto.response;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class SubscriptionResponse {
    private String type;
    private LocalDateTime startDate;
    private LocalDateTime endDate;
    private String status;
    private Boolean autoRenew;
    private Boolean isPremiumBenefitsActive;
}