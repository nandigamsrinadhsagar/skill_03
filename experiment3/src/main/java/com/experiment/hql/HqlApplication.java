package com.experiment.hql;

import com.experiment.hql.entity.Product;
import com.experiment.hql.repository.ProductRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;

import java.time.LocalDate;

@SpringBootApplication
public class HqlApplication {

    public static void main(String[] args) {
        SpringApplication.run(HqlApplication.class, args);
    }

    /**
     * TASK 2 – Seed additional product records on startup.
     * 20 products across 5 categories, varied prices and quantities,
     * to meaningfully exercise every HQL query (sort, paginate,
     * aggregate, LIKE, GROUP BY, WHERE).
     */
    @Bean
    CommandLineRunner seedData(ProductRepository repo) {
        return args -> {
            if (repo.count() == 0) {

                // ── Electronics ───────────────────────────────────
                save(repo, "Laptop Pro 15",        "Electronics",  1299.99, 12, "High-performance 15-inch laptop with 16GB RAM and SSD");
                save(repo, "Wireless Mouse",        "Electronics",    29.99, 150, "Ergonomic wireless mouse with long battery life");
                save(repo, "4K Monitor",            "Electronics",   599.99, 20, "27-inch 4K UHD IPS monitor with HDR support");
                save(repo, "Mechanical Keyboard",   "Electronics",   149.99, 45, "Tenkeyless mechanical keyboard with RGB backlighting");
                save(repo, "Bluetooth Headphones",  "Electronics",   199.99, 30, "Premium over-ear Bluetooth headphones with ANC");

                // ── Clothing ──────────────────────────────────────
                save(repo, "Running Shoes Pro",     "Clothing",       89.99, 75, "Lightweight running shoes with extra cushioning");
                save(repo, "Winter Jacket",         "Clothing",      189.99, 25, "Waterproof insulated winter jacket, windproof design");
                save(repo, "Cotton T-Shirt",        "Clothing",       19.99, 200, "100% organic cotton casual t-shirt");
                save(repo, "Denim Jeans Slim",      "Clothing",       59.99, 90, "Slim-fit stretch denim jeans, 5 colours");
                save(repo, "Sports Hoodie",         "Clothing",       44.99, 60, "Breathable sports hoodie with kangaroo pocket");

                // ── Books ─────────────────────────────────────────
                save(repo, "Clean Code",            "Books",          35.99, 40, "A handbook of agile software craftsmanship by Robert Martin");
                save(repo, "Design Patterns",       "Books",          54.99, 22, "Elements of reusable object-oriented software by Gang of Four");
                save(repo, "Spring Boot in Action", "Books",          39.99, 35, "Practical guide to Spring Boot application development");
                save(repo, "Pro Java Developer",    "Books",          49.99, 28, "Advanced Java programming techniques and best practices");

                // ── Sports ────────────────────────────────────────
                save(repo, "Yoga Mat Pro",          "Sports",         39.99, 55, "Non-slip eco-friendly yoga mat with alignment lines");
                save(repo, "Dumbbell Set 20kg",     "Sports",         99.99, 18, "Adjustable dumbbell set, 20kg per arm");
                save(repo, "Resistance Bands Set",  "Sports",         24.99, 80, "Set of 5 resistance bands for strength training");
                save(repo, "Smart Jump Rope",       "Sports",         29.99, 65, "Digital jump rope with calorie and jump counter");

                // ── Home ──────────────────────────────────────────
                save(repo, "Coffee Maker Pro",      "Home",           79.99, 38, "12-cup programmable coffee maker with thermal carafe");
                save(repo, "Air Purifier Smart",    "Home",          249.99, 15, "HEPA air purifier with smart WiFi control, 500 sqft");

                System.out.println("✅ " + repo.count() + " products seeded for Experiment 3.");
            }
        };
    }

    private void save(ProductRepository repo, String name, String category,
                      double price, int quantity, String description) {
        Product p = new Product(name, category, price, quantity, description);
        p.setAddedDate(LocalDate.now().minusDays((long)(Math.random() * 90)));
        repo.save(p);
    }
}
