package com.example.restaurantmenu.repository;

import com.example.restaurantmenu.model.Restaurant;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RestaurantRepository
        extends JpaRepository<Restaurant, Long> {
}