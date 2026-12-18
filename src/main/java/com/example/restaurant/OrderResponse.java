package com.example.restaurant;

import java.time.LocalDateTime;

public record OrderResponse(Long id, Integer tableNumber, String status, LocalDateTime orderedAt) {}