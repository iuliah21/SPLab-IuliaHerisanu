package com.example.restaurantmenu.controller;

import com.example.restaurantmenu.dto.*;
import com.example.restaurantmenu.model.*;
import com.example.restaurantmenu.repository.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class RestaurantController {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public RestaurantController(
            RestaurantRepository restaurantRepository,
            MenuRepository menuRepository,
            CategoryRepository categoryRepository,
            DishRepository dishRepository) {

        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    @PostMapping("/restaurants")
    @ResponseStatus(HttpStatus.CREATED)
    public Restaurant addRestaurant(
            @Valid @RequestBody RestaurantRequest request) {

        Restaurant restaurant = new Restaurant();

        restaurant.setName(request.name());
        restaurant.setAddress(request.address());

        return restaurantRepository.save(restaurant);
    }

    @PostMapping("/restaurants/{id}/menus")
    @ResponseStatus(HttpStatus.CREATED)
    public Menu addMenu(
            @PathVariable("id") Long restaurantId,
            @Valid @RequestBody MenuRequest request) {

        Restaurant restaurant = restaurantRepository
                .findById(restaurantId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found"));

        Menu menu = new Menu();

        menu.setName(request.name());
        menu.setRestaurant(restaurant);

        return menuRepository.save(menu);
    }

    @PostMapping("/menus/{id}/categories")
    @ResponseStatus(HttpStatus.CREATED)
    public Category addCategory(
            @PathVariable("id") Long menuId,
            @Valid @RequestBody CategoryRequest request) {

        Menu menu = menuRepository
                .findById(menuId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu not found"));

        Category category = new Category();

        category.setName(request.name());
        category.setMenu(menu);

        return categoryRepository.save(category);
    }

    @PostMapping("/categories/{id}/dishes")
    @ResponseStatus(HttpStatus.CREATED)
    public Dish addDish(
            @PathVariable("id") Long categoryId,
            @Valid @RequestBody DishRequest request) {

        Category category = categoryRepository
                .findById(categoryId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));

        Dish dish = new Dish();

        dish.setName(request.name());
        dish.setDescription(request.description());
        dish.setPrice(request.price());
        dish.setIngredients(request.ingredients());
        dish.setCalories(request.calories());
        dish.setPreparationTime(request.preparationTime());
        dish.setAvailable(request.available());
        dish.setCategory(category);

        return dishRepository.save(dish);
    }
}