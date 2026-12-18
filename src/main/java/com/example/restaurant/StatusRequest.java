package com.example.restaurant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record StatusRequest(
        @NotBlank(message = "Status is required")
        @Pattern(regexp = "NEW|PREPARING|SERVED", message = "Status must be NEW, PREPARING or SERVED")
        String status
) {
}