package com.example.restaurantmenu.config;

import com.example.restaurantmenu.model.*;
import com.example.restaurantmenu.repository.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner initializeData(
            RestaurantRepository restaurantRepository,
            MenuRepository menuRepository,
            CategoryRepository categoryRepository,
            DishRepository dishRepository) {

        return args -> {

            if (restaurantRepository.count() > 0) {
                return;
            }

            // Restaurant 1

            Restaurant bellaItalia = new Restaurant();
            bellaItalia.setName("Bella Italia");
            bellaItalia.setAddress("Strada Alba Iulia, Timisoara");
            restaurantRepository.save(bellaItalia);

            Menu italianMenu = new Menu();
            italianMenu.setName("Italian Menu");
            italianMenu.setRestaurant(bellaItalia);
            menuRepository.save(italianMenu);

            Category pizza = new Category();
            pizza.setName("Pizza");
            pizza.setMenu(italianMenu);
            categoryRepository.save(pizza);

            Category pasta = new Category();
            pasta.setName("Pasta");
            pasta.setMenu(italianMenu);
            categoryRepository.save(pasta);

            dishRepository.save(createDish(
                    "Pizza Margherita",
                    "Classic Italian pizza",
                    "35.00",
                    "Tomato sauce, mozzarella, basil",
                    750, 20, true, pizza
            ));

            dishRepository.save(createDish(
                    "Pizza Quattro Formaggi",
                    "Pizza with four types of cheese",
                    "42.00",
                    "Mozzarella, gorgonzola, parmesan, fontina",
                    920, 25, true, pizza
            ));

            dishRepository.save(createDish(
                    "Spaghetti Carbonara",
                    "Traditional Italian pasta",
                    "45.00",
                    "Pasta, eggs, parmesan, guanciale",
                    650, 20, true, pasta
            ));

            dishRepository.save(createDish(
                    "Penne Arrabbiata",
                    "Pasta with spicy tomato sauce",
                    "36.00",
                    "Pasta, tomatoes, garlic, chili",
                    520, 15, true, pasta
            ));

            // Restaurant 2

            Restaurant urbanGrill = new Restaurant();
            urbanGrill.setName("Urban Grill");
            urbanGrill.setAddress("Piata Unirii, Timisoara");
            restaurantRepository.save(urbanGrill);

            Menu americanMenu = new Menu();
            americanMenu.setName("American Menu");
            americanMenu.setRestaurant(urbanGrill);
            menuRepository.save(americanMenu);

            Category burgers = new Category();
            burgers.setName("Burgers");
            burgers.setMenu(americanMenu);
            categoryRepository.save(burgers);

            Category desserts = new Category();
            desserts.setName("Desserts");
            desserts.setMenu(americanMenu);
            categoryRepository.save(desserts);

            dishRepository.save(createDish(
                    "Classic Cheeseburger",
                    "Classic beef burger with cheddar",
                    "39.00",
                    "Beef, cheddar, lettuce, tomato, burger sauce",
                    850, 20, true, burgers
            ));

            dishRepository.save(createDish(
                    "Crispy Chicken Burger",
                    "Burger with crispy chicken",
                    "37.00",
                    "Chicken, lettuce, mayonnaise, brioche bun",
                    720, 20, true, burgers
            ));

            dishRepository.save(createDish(
                    "New York Cheesecake",
                    "Cheesecake with strawberry sauce",
                    "26.00",
                    "Cream cheese, biscuits, strawberry sauce",
                    420, 10, true, desserts
            ));

            dishRepository.save(createDish(
                    "Chocolate Brownie",
                    "Chocolate brownie with ice cream",
                    "24.00",
                    "Chocolate, butter, eggs, vanilla ice cream",
                    480, 15, false, desserts
            ));

            System.out.println("Sample data initialized successfully.");
        };
    }

    private Dish createDish(
            String name,
            String description,
            String price,
            String ingredients,
            int calories,
            int preparationTime,
            boolean available,
            Category category) {

        Dish dish = new Dish();

        dish.setName(name);
        dish.setDescription(description);
        dish.setPrice(new BigDecimal(price));
        dish.setIngredients(ingredients);
        dish.setCalories(calories);
        dish.setPreparationTime(preparationTime);
        dish.setAvailable(available);
        dish.setCategory(category);

        return dish;
    }
}