package com.closet.inventory.application;

import com.closet.inventory.domain.Product;
import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.repository.ProductRepository;
import com.closet.inventory.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import java.util.List;

@Service
public class StorefrontHandler {
    private final ShopRepository shops;
    private final ProductRepository products;
    public StorefrontHandler(ShopRepository shops, ProductRepository products) { this.shops = shops; this.products = products; }
    public List<Shop> browseShops(String query) { return shops.findActive(query == null ? "" : query.trim()); }
    public Shop shop(Long id) { return shops.findById(id).orElseThrow(() -> new IllegalArgumentException("Shop not found")); }
    public List<Product> products(Long shopId, String query) {
        shop(shopId);
        return products.findActiveByShop(shopId, query == null ? "" : query.trim());
    }
}