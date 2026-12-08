package com.example.restaurantmenu;

import com.example.restaurantmenu.controller.RestaurantController;
import com.example.restaurantmenu.controller.SummaryController;
import com.example.restaurantmenu.controller.ManagementController;
import com.example.restaurantmenu.dto.*;
import com.example.restaurantmenu.model.*;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class RestaurantMenuApplicationTests {

    @Autowired
    private RestaurantController restaurantController;

    @Autowired
    private SummaryController summaryController;

    @Autowired
    private ManagementController managementController;

    @Test
    void contextLoads() {
        assertNotNull(restaurantController);
        assertNotNull(summaryController);
        assertNotNull(managementController);
    }

    @Test
    void testAddRestaurant() {

        Restaurant restaurant =
                restaurantController.addRestaurant(
                        new RestaurantRequest(
                                "Test Restaurant",
                                "Timisoara"
                        )
                );

        assertNotNull(restaurant.getId());
        assertEquals("Test Restaurant", restaurant.getName());
        assertEquals("Timisoara", restaurant.getAddress());
    }

    @Test
    void testTreeStructure() {

        Restaurant restaurant =
                restaurantController.addRestaurant(
                        new RestaurantRequest(
                                "La Tavola",
                                "Timisoara"
                        )
                );

        Menu menu = restaurantController.addMenu(
                restaurant.getId(),
                new MenuRequest("Dinner Menu")
        );

        Category category = restaurantController.addCategory(
                menu.getId(),
                new CategoryRequest("Pasta")
        );

        Dish dish = restaurantController.addDish(
                category.getId(),
                new DishRequest(
                        "Carbonara",
                        "Italian pasta",
                        new BigDecimal("45.00"),
                        "Pasta, eggs, parmesan",
                        650,
                        20,
                        true
                )
        );

        assertNotNull(dish.getId());

        assertEquals(
                1,
                restaurantController.getMenus(
                        restaurant.getId()
                ).size()
        );

        assertEquals(
                1,
                restaurantController.getCategories(
                        menu.getId()
                ).size()
        );

        assertEquals(
                1,
                restaurantController.getDishes(
                        category.getId()
                ).size()
        );

        assertFalse(
                restaurantController.getTree().isEmpty()
        );
    }

    @Test
    void testSummary() {

        Restaurant restaurant =
                restaurantController.addRestaurant(
                        new RestaurantRequest(
                                "Summary Restaurant",
                                "Timisoara"
                        )
                );

        Menu menu = restaurantController.addMenu(
                restaurant.getId(),
                new MenuRequest("Lunch")
        );

        Category category = restaurantController.addCategory(
                menu.getId(),
                new CategoryRequest("Main Course")
        );

        restaurantController.addDish(
                category.getId(),
                new DishRequest(
                        "Chicken",
                        "Grilled chicken",
                        new BigDecimal("40.00"),
                        "Chicken",
                        500,
                        25,
                        true
                )
        );

        SummaryResponse summary =
                summaryController.getSummary();

        assertEquals(1, summary.totalRestaurants());
        assertEquals(1, summary.totalMenus());
        assertEquals(1, summary.totalCategories());
        assertEquals(1, summary.totalDishes());
        assertEquals(1, summary.availableDishes());

        assertEquals(
                0,
                new BigDecimal("40.00")
                        .compareTo(summary.averagePrice())
        );
    }

    @Test
    void testUpdateRestaurant() {

        Restaurant restaurant =
                restaurantController.addRestaurant(
                        new RestaurantRequest(
                                "Old Name",
                                "Timisoara"
                        )
                );

        Restaurant updated =
                managementController.updateRestaurant(
                        restaurant.getId(),
                        new RestaurantRequest(
                                "New Name",
                                "Arad"
                        )
                );

        assertEquals("New Name", updated.getName());
        assertEquals("Arad", updated.getAddress());
    }

    @Test
    void testDeleteRestaurant() {

        Restaurant restaurant =
                restaurantController.addRestaurant(
                        new RestaurantRequest(
                                "Temporary Restaurant",
                                "Timisoara"
                        )
                );

        managementController.deleteRestaurant(
                restaurant.getId()
        );

        boolean exists = restaurantController
                .getRestaurants()
                .stream()
                .anyMatch(r ->
                        r.getId().equals(restaurant.getId())
                );

        assertFalse(exists);
    }
}