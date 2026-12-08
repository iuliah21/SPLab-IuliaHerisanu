package com.example.restaurantmenu.controller;

import com.example.restaurantmenu.dto.*;
import com.example.restaurantmenu.model.*;
import com.example.restaurantmenu.repository.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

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

    // ADD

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

    // VIEW

    @GetMapping("/restaurants")
    public List<Restaurant> getRestaurants() {
        return restaurantRepository.findAll();
    }

    @GetMapping("/restaurants/{id}/menus")
    public List<Menu> getMenus(
            @PathVariable("id") Long restaurantId) {

        return menuRepository.findByRestaurantId(restaurantId);
    }

    @GetMapping("/menus/{id}/categories")
    public List<Category> getCategories(
            @PathVariable("id") Long menuId) {

        return categoryRepository.findByMenuId(menuId);
    }

    @GetMapping("/categories/{id}/dishes")
    public List<Dish> getDishes(
            @PathVariable("id") Long categoryId) {

        return dishRepository.findByCategoryId(categoryId);
    }

    // VIEW TREE STRUCTURE

    @GetMapping("/tree")
    public List<Map<String, Object>> getTree() {

        return restaurantRepository.findAll().stream()
                .map(restaurant -> Map.<String, Object>of(
                        "id", restaurant.getId(),
                        "name", restaurant.getName(),
                        "address", restaurant.getAddress(),
                        "menus", menuRepository
                                .findByRestaurantId(restaurant.getId())
                                .stream()
                                .map(menu -> Map.<String, Object>of(
                                        "id", menu.getId(),
                                        "name", menu.getName(),
                                        "categories", categoryRepository
                                                .findByMenuId(menu.getId())
                                                .stream()
                                                .map(category -> Map.<String, Object>of(
                                                        "id", category.getId(),
                                                        "name", category.getName(),
                                                        "dishes", dishRepository
                                                                .findByCategoryId(category.getId())
                                                ))
                                                .toList()
                                ))
                                .toList()
                ))
                .toList();
    }
}