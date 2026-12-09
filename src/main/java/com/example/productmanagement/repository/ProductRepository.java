package com.example.productmanagement.repository;

import com.example.productmanagement.entity.Product;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentSkipListMap;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * In-memory repository (no database). Data lives only while the app is running.
 * ProductID is auto-incremented starting from 1.
 */
@Repository
public class ProductRepository {

    private final Map<Integer, Product> store = new ConcurrentSkipListMap<>();
    private final AtomicInteger idSequence = new AtomicInteger(0);

    /** Insert (new id is auto-generated) or update (id already set). */
    public Product save(Product product) {
        if (product.getProductId() == null) {
            product.setProductId(idSequence.incrementAndGet());
        }
        store.put(product.getProductId(), product);
        return product;
    }

    public Optional<Product> findById(Integer id) {
        return Optional.ofNullable(store.get(id));
    }

    /** All products ordered by ProductID. */
    public List<Product> findAll() {
        return store.values().stream().toList();
    }

    public void delete(Product product) {
        store.remove(product.getProductId());
    }

    // ---- Custom query signatures from the specification ----

    public List<Product> findByPriceGreaterThanEqual(BigDecimal minPrice) {
        return store.values().stream()
                .filter(p -> p.getPrice().compareTo(minPrice) >= 0)
                .toList();
    }

    public List<Product> findByCategoryIgnoreCase(String category) {
        return store.values().stream()
                .filter(p -> p.getCategory().equalsIgnoreCase(category))
                .toList();
    }

    /** Top N products by quantity (highest first); N = pageable.getPageSize(). */
    public List<Product> findTopNByOrderByQuantityDesc(Pageable pageable) {
        return store.values().stream()
                .sorted(Comparator.comparing(Product::getQuantity).reversed())
                .limit(pageable.getPageSize())
                .toList();
    }
}
