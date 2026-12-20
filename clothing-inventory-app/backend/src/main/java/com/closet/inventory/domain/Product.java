package com.closet.inventory.domain;

import java.math.BigDecimal;

public record Product(Long id, Long shopId, String sku, String name, String category, String description,
                      String size, String color, BigDecimal price, BigDecimal discountPercent,
                      int stock, String imageUrl, boolean active) {
    public Product {
        new Money(price);
        if (discountPercent == null || discountPercent.signum() < 0 || discountPercent.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        if (stock < 0) throw new IllegalArgumentException("Stock cannot be negative");
    }
    public BigDecimal sellingPrice() { return new Money(price).discountedBy(discountPercent).amount(); }
    public Product withStock(int next) { return new Product(id, shopId, sku, name, category, description, size, color, price, discountPercent, next, imageUrl, active); }
}