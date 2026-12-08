package com.example.restaurantmenu.controller;

import com.example.restaurantmenu.dto.SummaryResponse;
import com.example.restaurantmenu.model.Dish;
import com.example.restaurantmenu.repository.*;

import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

@RestController
@RequestMapping("/api")
public class SummaryController {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public SummaryController(
            RestaurantRepository restaurantRepository,
            MenuRepository menuRepository,
            CategoryRepository categoryRepository,
            DishRepository dishRepository) {

        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    @GetMapping("/summary")
    public SummaryResponse getSummary() {

        List<Dish> dishes = dishRepository.findAll();

        return calculateSummary(
                restaurantRepository.count(),
                menuRepository.count(),
                categoryRepository.count(),
                dishes
        );
    }

    private SummaryResponse calculateSummary(
            long totalRestaurants,
            long totalMenus,
            long totalCategories,
            List<Dish> dishes) {

        long totalDishes = dishes.size();

        long availableDishes = dishes.stream()
                .filter(Dish::isAvailable)
                .count();

        long unavailableDishes =
                totalDishes - availableDishes;

        BigDecimal totalPrice = dishes.stream()
                .map(Dish::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        BigDecimal averagePrice = totalDishes == 0
                ? BigDecimal.ZERO
                : totalPrice.divide(
                BigDecimal.valueOf(totalDishes),
                2,
                RoundingMode.HALF_UP
        );

        BigDecimal minPrice = dishes.stream()
                .map(Dish::getPrice)
                .min(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        BigDecimal maxPrice = dishes.stream()
                .map(Dish::getPrice)
                .max(BigDecimal::compareTo)
                .orElse(BigDecimal.ZERO);

        double averageCalories = dishes.stream()
                .mapToInt(Dish::getCalories)
                .average()
                .orElse(0);

        double averagePreparationTime = dishes.stream()
                .mapToInt(Dish::getPreparationTime)
                .average()
                .orElse(0);

        return new SummaryResponse(
                totalRestaurants,
                totalMenus,
                totalCategories,
                totalDishes,
                availableDishes,
                unavailableDishes,
                averagePrice,
                minPrice,
                maxPrice,
                averageCalories,
                averagePreparationTime
        );
    }
}