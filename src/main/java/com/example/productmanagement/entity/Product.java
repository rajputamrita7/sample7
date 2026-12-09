package com.example.productmanagement.entity;

import java.math.BigDecimal;

/** Plain model class (no database). productId is auto-incremented by the repository. */
public class Product {

    private Integer productId;
    private String productName;
    private String category;
    private BigDecimal price;
    private Integer quantity;

    public Product() {
    }

    public Product(Integer productId, String productName, String category, BigDecimal price, Integer quantity) {
        this.productId = productId;
        this.productName = productName;
        this.category = category;
        this.price = price;
        this.quantity = quantity;
    }

    public Integer getProductId() { return productId; }
    public void setProductId(Integer productId) { this.productId = productId; }

    public String getProductName() { return productName; }
    public void setProductName(String productName) { this.productName = productName; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public Integer getQuantity() { return quantity; }
    public void setQuantity(Integer quantity) { this.quantity = quantity; }
}
