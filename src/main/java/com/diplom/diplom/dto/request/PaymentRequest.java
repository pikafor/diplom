package com.diplom.diplom.dto.request;

import lombok.Data;

@Data
public class PaymentRequest {
    private Integer coinAmount;
    private String paymentMethod;
}