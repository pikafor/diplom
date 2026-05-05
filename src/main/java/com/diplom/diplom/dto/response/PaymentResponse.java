package com.diplom.diplom.dto.response;

import lombok.Data;

@Data
public class PaymentResponse {
    private String sessionId;
    private String paymentUrl;
    private Integer amount;
    private String currency;
    private String status;
}