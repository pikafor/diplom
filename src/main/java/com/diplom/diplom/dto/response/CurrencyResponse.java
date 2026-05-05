package com.diplom.diplom.dto.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CurrencyResponse {
    private Integer coins;
    private Integer gems;
    private Integer totalCoinsEarned;
    private Integer totalGemsEarned;
}