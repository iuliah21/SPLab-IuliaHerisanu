package com.example.restaurantmenu.controller;

import com.example.restaurantmenu.dto.*;
import com.example.restaurantmenu.model.*;
import com.example.restaurantmenu.repository.*;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api")
public class ManagementController {

    private final RestaurantRepository restaurantRepository;
    private final MenuRepository menuRepository;
    private final CategoryRepository categoryRepository;
    private final DishRepository dishRepository;

    public ManagementController(
            RestaurantRepository restaurantRepository,
            MenuRepository menuRepository,
            CategoryRepository categoryRepository,
            DishRepository dishRepository) {

        this.restaurantRepository = restaurantRepository;
        this.menuRepository = menuRepository;
        this.categoryRepository = categoryRepository;
        this.dishRepository = dishRepository;
    }

    // UPDATE RESTAURANT

    @PutMapping("/restaurants/{id}")
    public Restaurant updateRestaurant(
            @PathVariable("id") Long id,
            @Valid @RequestBody RestaurantRequest request) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found"));

        restaurant.setName(request.name());
        restaurant.setAddress(request.address());

        return restaurantRepository.save(restaurant);
    }

    // UPDATE MENU

    @PutMapping("/menus/{id}")
    public Menu updateMenu(
            @PathVariable("id") Long id,
            @Valid @RequestBody MenuRequest request) {

        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu not found"));

        menu.setName(request.name());

        return menuRepository.save(menu);
    }

    // UPDATE CATEGORY

    @PutMapping("/categories/{id}")
    public Category updateCategory(
            @PathVariable("id") Long id,
            @Valid @RequestBody CategoryRequest request) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));

        category.setName(request.name());

        return categoryRepository.save(category);
    }

    // UPDATE DISH

    @PutMapping("/dishes/{id}")
    public Dish updateDish(
            @PathVariable("id") Long id,
            @Valid @RequestBody DishRequest request) {

        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dish not found"));

        dish.setName(request.name());
        dish.setDescription(request.description());
        dish.setPrice(request.price());
        dish.setIngredients(request.ingredients());
        dish.setCalories(request.calories());
        dish.setPreparationTime(request.preparationTime());
        dish.setAvailable(request.available());

        return dishRepository.save(dish);
    }

    // DELETE DISH

    @DeleteMapping("/dishes/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteDish(@PathVariable("id") Long id) {

        Dish dish = dishRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Dish not found"));

        dishRepository.delete(dish);
    }

    // DELETE CATEGORY

    @DeleteMapping("/categories/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteCategory(@PathVariable("id") Long id) {

        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Category not found"));

        dishRepository.deleteAll(
                dishRepository.findByCategoryId(id));

        categoryRepository.delete(category);
    }

    // DELETE MENU

    @DeleteMapping("/menus/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteMenu(@PathVariable("id") Long id) {

        Menu menu = menuRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Menu not found"));

        for (Category category : categoryRepository.findByMenuId(id)) {
            deleteCategory(category.getId());
        }

        menuRepository.delete(menu);
    }

    // DELETE RESTAURANT

    @DeleteMapping("/restaurants/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Transactional
    public void deleteRestaurant(@PathVariable("id") Long id) {

        Restaurant restaurant = restaurantRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Restaurant not found"));

        for (Menu menu : menuRepository.findByRestaurantId(id)) {
            deleteMenu(menu.getId());
        }

        restaurantRepository.delete(restaurant);
    }
}