package com.closet.inventory.domain.repository;
import com.closet.inventory.domain.Product;
import java.util.List;
import java.util.Optional;
public interface ProductRepository {
    List<Product> findActiveByShop(Long shopId, String query);
    List<Product> findByShop(Long shopId);
    Optional<Product> findByIdAndShop(Long productId, Long shopId);
    Optional<Product> lockById(Long productId);
    Product save(Product product);
    void delete(Product product);
}