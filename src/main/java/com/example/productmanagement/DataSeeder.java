package com.example.productmanagement;

import com.example.productmanagement.entity.Product;
import com.example.productmanagement.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/** Loads sample products at startup when app.seed-data=true. */
@Component
public class DataSeeder implements CommandLineRunner {

    private final ProductRepository repository;

    @Value("${app.seed-data:false}")
    private boolean seed;

    public DataSeeder(ProductRepository repository) {
        this.repository = repository;
    }

    @Override
    public void run(String... args) {
        if (!seed) return;
        repository.save(new Product(null, "Laptop", "Electronics", new BigDecimal("55000.00"), 15));
        repository.save(new Product(null, "Wireless Mouse", "Electronics", new BigDecimal("799.00"), 4));
        repository.save(new Product(null, "Notebook", "Stationery", new BigDecimal("45.50"), 120));
        repository.save(new Product(null, "Office Chair", "Furniture", new BigDecimal("6500.00"), 3));
        repository.save(new Product(null, "Pen Pack", "Stationery", new BigDecimal("120.00"), 60));
    }
}
