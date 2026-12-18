package com.example.restaurant;

public record MenuItemResponse(
        Long id,
        String name,
        int price,
        boolean available,
        Long categoryId,
        String categoryName
) {
}