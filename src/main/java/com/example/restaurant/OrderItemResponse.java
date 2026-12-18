package com.example.restaurant;

public record OrderItemResponse(
        Long id,
        Long menuItemId,
        String menuItemName,
        Integer quantity,
        Integer unitPrice,
        Integer lineTotal
) {
}