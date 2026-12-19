package com.example.restaurant;

import java.math.BigDecimal;
import java.util.List;

public class OrderItemsResponse {

    private Long orderId;
    private List<OrderItemResponse> items;
    private BigDecimal total;

    public OrderItemsResponse(Long orderId, List<OrderItemResponse> items, BigDecimal total) {
        this.orderId = orderId;
        this.items = items;
        this.total = total;
    }

    public Long getOrderId() { return orderId; }
    public List<OrderItemResponse> getItems() { return items; }
    public BigDecimal getTotal() { return total; }
}