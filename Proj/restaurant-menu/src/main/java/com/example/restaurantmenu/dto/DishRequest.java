package com.example.restaurantmenu.dto;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record DishRequest(
        @NotBlank String name,
        String description,
        @NotNull @Positive BigDecimal price,
        String ingredients,
        @PositiveOrZero int calories,
        @PositiveOrZero int preparationTime,
        boolean available
) {
}