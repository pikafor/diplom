package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class SubscriptionRequest {
    private String type;
    private Boolean autoRenew;
}