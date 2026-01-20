package com.tarsem.SpringEcom.model.dto;

public record OrderItemRequest(
        Long productId,
        int quantity
) { }
