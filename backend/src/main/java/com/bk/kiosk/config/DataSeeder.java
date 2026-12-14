package com.bk.kiosk.config;

import java.math.BigDecimal;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import com.bk.kiosk.entity.Category;
import com.bk.kiosk.entity.MenuItem;
import com.bk.kiosk.repository.CategoryRepository;
import com.bk.kiosk.repository.MenuItemRepository;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final CategoryRepository categoryRepo;
    private final MenuItemRepository itemRepo;

    @Override
    public void run(String... args) {
        if (categoryRepo.count() > 0) {
            return; // Already seeded
        }

        Category burgers = categoryRepo.save(Category.builder()
                .name("Burgers")
                .description("Flame-grilled favorites")
                .displayOrder(1)
                .build());

        Category sides = categoryRepo.save(Category.builder()
                .name("Sides")
                .description("Fries, onion rings, and more")
                .displayOrder(2)
                .build());

        Category drinks = categoryRepo.save(Category.builder()
                .name("Drinks")
                .description("Cold beverages")
                .displayOrder(3)
                .build());

        Category combos = categoryRepo.save(Category.builder()
                .name("Combos")
                .description("Meal deals")
                .displayOrder(4)
                .build());

        // Burgers
        itemRepo.save(MenuItem.builder()
                .name("Whopper")
                .description("Flame-grilled beef, fresh veggies")
                .price(new BigDecimal("6.99"))
                .category(burgers)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Double Cheeseburger")
                .description("Two beef patties, melted cheese")
                .price(new BigDecimal("5.49"))
                .category(burgers)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Bacon King")
                .description("Two patties, crispy bacon, cheese")
                .price(new BigDecimal("7.99"))
                .category(burgers)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Veggie Burger")
                .description("Plant-based patty with fresh toppings")
                .price(new BigDecimal("5.99"))
                .category(burgers)
                .build());

        // Sides
        itemRepo.save(MenuItem.builder()
                .name("French Fries (Medium)")
                .description("Crispy golden fries")
                .price(new BigDecimal("2.99"))
                .category(sides)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Onion Rings")
                .description("Crunchy battered onion rings")
                .price(new BigDecimal("3.49"))
                .category(sides)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Mozzarella Sticks")
                .description("Six cheesy sticks with marinara")
                .price(new BigDecimal("4.29"))
                .category(sides)
                .build());

        // Drinks
        itemRepo.save(MenuItem.builder()
                .name("Coca-Cola (Medium)")
                .description("Ice-cold classic")
                .price(new BigDecimal("1.99"))
                .category(drinks)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Sprite")
                .description("Lemon-lime refreshment")
                .price(new BigDecimal("1.99"))
                .category(drinks)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Chocolate Milkshake")
                .description("Thick and creamy")
                .price(new BigDecimal("3.99"))
                .category(drinks)
                .build());

        // Combos
        itemRepo.save(MenuItem.builder()
                .name("Whopper Combo")
                .description("Whopper + Fries + Drink")
                .price(new BigDecimal("10.99"))
                .category(combos)
                .build());

        itemRepo.save(MenuItem.builder()
                .name("Double Cheeseburger Combo")
                .description("Double Cheeseburger + Fries + Drink")
                .price(new BigDecimal("9.49"))
                .category(combos)
                .build());

        System.out.println("✅ Seeded " + categoryRepo.count() + " categories and "
                + itemRepo.count() + " menu items");
    }
}