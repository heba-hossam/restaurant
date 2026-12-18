package com.example.restaurant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderItemRequest(
        @NotNull(message = "menuItemId is required")
        Long menuItemId,

        @NotNull(message = "quantity is required")
        @Min(value = 1, message = "quantity must be between 1 and 20")
        @Max(value = 20, message = "quantity must be between 1 and 20")
        Integer quantity
) {
}