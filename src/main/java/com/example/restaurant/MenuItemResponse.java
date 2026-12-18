package com.example.restaurant;

public record MenuItemResponse(
        Long id,
        String name,
        Integer price,
        Boolean available,
        Long categoryId,
        String categoryName
) {
}