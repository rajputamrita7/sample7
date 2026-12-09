package com.example.productmanagement.controller;

import com.example.productmanagement.dto.ProductDTO;
import com.example.productmanagement.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {

    private final ProductService service;

    public ProductController(ProductService service) {
        this.service = service;
    }

    // ProductAdd - POST /api/v1/products -> 201
    @PostMapping
    public ResponseEntity<ProductDTO> addProduct(@Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.addProduct(dto));
    }

    // ProductDisplay - GET /api/v1/products -> 200 (optional ?sort=asc|desc by quantity)
    @GetMapping
    public ResponseEntity<List<ProductDTO>> getAllProducts(@RequestParam(required = false) String sort) {
        return ResponseEntity.ok(service.getAllProducts(sort));
    }

    // ProductGetById - GET /api/v1/products/{productId} -> 200
    @GetMapping("/{productId}")
    public ResponseEntity<ProductDTO> getProductById(@PathVariable Integer productId) {
        return ResponseEntity.ok(service.getProductById(productId));
    }

    // ProductUpdate - PUT /api/v1/products/{productId} -> 200
    @PutMapping("/{productId}")
    public ResponseEntity<ProductDTO> updateProduct(@PathVariable Integer productId,
                                                    @Valid @RequestBody ProductDTO dto) {
        return ResponseEntity.ok(service.updateProduct(productId, dto));
    }

    // ProductDelete - DELETE /api/v1/products/{productId} -> 204
    @DeleteMapping("/{productId}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Integer productId) {
        service.deleteProduct(productId);
        return ResponseEntity.noContent().build();
    }

    // Rep: Price - GET /api/v1/products/reports/price?minPrice=
    @GetMapping("/reports/price")
    public ResponseEntity<List<ProductDTO>> priceReport(@RequestParam BigDecimal minPrice) {
        return ResponseEntity.ok(service.getProductsByMinPrice(minPrice));
    }

    // Rep: Category - GET /api/v1/products/reports/category?category=
    @GetMapping("/reports/category")
    public ResponseEntity<List<ProductDTO>> categoryReport(@RequestParam String category) {
        return ResponseEntity.ok(service.getProductsByCategory(category));
    }

    // Rep: TopStock - GET /api/v1/products/reports/top-stock?limit=
    @GetMapping("/reports/top-stock")
    public ResponseEntity<List<ProductDTO>> topStockReport(@RequestParam(defaultValue = "5") int limit) {
        return ResponseEntity.ok(service.getTopStockProducts(limit));
    }
}
