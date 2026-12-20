package com.closet.inventory.application;

import com.closet.inventory.domain.Product;
import com.closet.inventory.domain.repository.ProductRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OwnerCatalogHandler {
    private final ProductRepository products;
    public OwnerCatalogHandler(ProductRepository products) { this.products = products; }
    public List<Product> list(Long shopId) { return products.findByShop(shopId); }
    @Transactional public Product create(Long shopId, Product input) { return products.save(new Product(null, shopId, input.sku().trim(), input.name().trim(), input.category().trim(), input.description(), input.size(), input.color(), input.price(), input.discountPercent(), input.stock(), input.imageUrl(), true)); }
    @Transactional public Product update(Long shopId, Long id, Product input) {
        Product old = products.findByIdAndShop(id, shopId).orElseThrow(() -> new IllegalArgumentException("Product not found"));
        return products.save(new Product(old.id(), shopId, input.sku().trim(), input.name().trim(), input.category().trim(), input.description(), input.size(), input.color(), input.price(), input.discountPercent(), input.stock(), input.imageUrl(), old.active()));
    }
    @Transactional public void delete(Long shopId, Long id) { Product p = products.findByIdAndShop(id, shopId).orElseThrow(() -> new IllegalArgumentException("Product not found")); products.delete(p); }
}