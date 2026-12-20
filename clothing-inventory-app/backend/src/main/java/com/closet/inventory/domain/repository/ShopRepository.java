package com.closet.inventory.domain.repository;
import com.closet.inventory.domain.Shop;
import java.util.List;
import java.util.Optional;
public interface ShopRepository {
    List<Shop> findActive(String query);
    List<Shop> findAll();
    Optional<Shop> findById(Long id);
    Optional<Shop> findAnyById(Long id);
    Shop save(Shop shop);
    void deactivate(Long id);
}
