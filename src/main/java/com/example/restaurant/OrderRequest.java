package com.example.restaurant;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderRequest(
        @NotNull(message = "Table number is required")
        @Min(value = 1, message = "Table number must be between 1 and 50")
        @Max(value = 50, message = "Table number must be between 1 and 50")
        Integer tableNumber
) {}