package com.example.restaurant;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record MenuItemRequest(
        @NotBlank(message = "Name is required")
        @Size(max = 255, message = "Name must be at most 255 characters")
        String name,

        @NotNull(message = "Price is required")
        @Min(value = 1, message = "Price must be at least 1")
        Integer price,

        Boolean available,

        @NotNull(message = "Category id is required")
        Long categoryId
) {
}