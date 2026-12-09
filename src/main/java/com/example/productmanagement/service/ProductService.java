package com.example.productmanagement.service;

import com.example.productmanagement.dto.ProductDTO;

import java.math.BigDecimal;
import java.util.List;

public interface ProductService {

    ProductDTO addProduct(ProductDTO dto);

    /** @param sort optional: "asc" or "desc" to sort by quantity; null = by id */
    List<ProductDTO> getAllProducts(String sort);

    ProductDTO getProductById(Integer productId);

    ProductDTO updateProduct(Integer productId, ProductDTO dto);

    void deleteProduct(Integer productId);

    List<ProductDTO> getProductsByMinPrice(BigDecimal minPrice);

    List<ProductDTO> getProductsByCategory(String category);

    List<ProductDTO> getTopStockProducts(int limit);
}
