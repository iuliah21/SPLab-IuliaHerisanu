package com.example.restaurantmenu.repository;

import com.example.restaurantmenu.model.Dish;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DishRepository
        extends JpaRepository<Dish, Long> {

    List<Dish> findByCategoryId(Long categoryId);

    List<Dish> findByAvailableTrue();

    long countByAvailableTrue();
}