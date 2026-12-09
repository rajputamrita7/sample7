package com.example.productmanagement.service;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.entity.Product;
import com.example.productmanagement.exception.ResourceNotFoundException;
import com.example.productmanagement.repository.ProductRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class ProductServiceImpl implements ProductService {

    private final ProductRepository repository;

    @Value("${app.low-stock-threshold:10}")
    private int lowStockThreshold;

    public ProductServiceImpl(ProductRepository repository) {
        this.repository = repository;
    }

    // ---------------- CRUD ----------------

    @Override
    public ProductDTO addProduct(ProductDTO dto) {
        validate(dto);
        Product product = new Product();
        applyDto(product, dto);
        return toDto(repository.save(product));
    }

    @Override
    public List<ProductDTO> getAllProducts(String sort) {
        List<Product> products = repository.findAll();
        if ("asc".equalsIgnoreCase(sort)) {
            products = products.stream().sorted(Comparator.comparing(Product::getQuantity)).toList();
        } else if ("desc".equalsIgnoreCase(sort)) {
            products = products.stream().sorted(Comparator.comparing(Product::getQuantity).reversed()).toList();
        }
        return products.stream().map(this::toDto).toList();
    }

    @Override
    public ProductDTO getProductById(Integer productId) {
        return toDto(findOrThrow(productId));
    }

    @Override
    public ProductDTO updateProduct(Integer productId, ProductDTO dto) {
        validate(dto);
        Product existing = findOrThrow(productId);
        applyDto(existing, dto);
        return toDto(repository.save(existing));
    }

    @Override
    public void deleteProduct(Integer productId) {
        repository.delete(findOrThrow(productId));
    }

    // ---------------- Reports ----------------

    @Override
    public List<ProductDTO> getProductsByMinPrice(BigDecimal minPrice) {
        if (minPrice == null || minPrice.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("minPrice must be 0.00 or more");
        }
        return repository.findByPriceGreaterThanEqual(minPrice).stream().map(this::toDto).toList();
    }

    @Override
    public List<ProductDTO> getProductsByCategory(String category) {
        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("category must not be blank");
        }
        return repository.findByCategoryIgnoreCase(category.trim()).stream().map(this::toDto).toList();
    }

    @Override
    public List<ProductDTO> getTopStockProducts(int limit) {
        if (limit <= 0) {
            throw new IllegalArgumentException("limit must be greater than 0");
        }
        return repository.findTopNByOrderByQuantityDesc(PageRequest.of(0, limit))
                .stream().map(this::toDto).toList();
    }

    // ---------------- Helpers ----------------

    private Product findOrThrow(Integer id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found with id " + id));
    }

    /** Business validations: Price > 0.00 and Quantity >= 0. */
    private void validate(ProductDTO dto) {
        if (dto.getProductName() == null || dto.getProductName().isBlank()) {
            throw new IllegalArgumentException("Product name is required");
        }
        if (dto.getCategory() == null || dto.getCategory().isBlank()) {
            throw new IllegalArgumentException("Category is required");
        }
        if (dto.getPrice() == null || dto.getPrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Price must be greater than 0.00");
        }
        if (dto.getQuantity() == null || dto.getQuantity() < 0) {
            throw new IllegalArgumentException("Quantity must be 0 or more");
        }
    }

    private void applyDto(Product product, ProductDTO dto) {
        product.setProductName(dto.getProductName().trim());
        product.setCategory(dto.getCategory().trim());
        product.setPrice(dto.getPrice());
        product.setQuantity(dto.getQuantity());
    }

    /** Model -> DTO, including the low-stock calculation. */
    private ProductDTO toDto(Product p) {
        ProductDTO dto = new ProductDTO();
        dto.setProductId(p.getProductId());
        dto.setProductName(p.getProductName());
        dto.setCategory(p.getCategory());
        dto.setPrice(p.getPrice());
        dto.setQuantity(p.getQuantity());
        dto.setLowStock(p.getQuantity() != null && p.getQuantity() < lowStockThreshold);
        return dto;
    }
}
