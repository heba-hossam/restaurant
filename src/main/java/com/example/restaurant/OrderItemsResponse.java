package com.example.restaurant;

import java.util.List;

public record OrderItemsResponse(
        Long orderId,
        List<OrderItemResponse> items,
        Integer total
) {
}