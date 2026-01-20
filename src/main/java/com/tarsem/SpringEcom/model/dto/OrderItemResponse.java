package com.tarsem.SpringEcom.model.dto;

import java.math.BigDecimal;

public record OrderItemResponse(
        String productId,
        int quantity,
        BigDecimal totalPrice
) {
}
