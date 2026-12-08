package com.example.restaurantmenu.dto;

import java.math.BigDecimal;

public record SummaryResponse(
        long totalRestaurants,
        long totalMenus,
        long totalCategories,
        long totalDishes,
        long availableDishes,
        long unavailableDishes,
        BigDecimal averagePrice,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        double averageCalories,
        double averagePreparationTime
) {
}