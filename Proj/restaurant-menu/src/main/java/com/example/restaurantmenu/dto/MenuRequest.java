package com.example.restaurantmenu.dto;

import jakarta.validation.constraints.NotBlank;

public record MenuRequest(
        @NotBlank String name
) {
}