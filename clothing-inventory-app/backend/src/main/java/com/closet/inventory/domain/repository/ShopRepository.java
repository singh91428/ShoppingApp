package com.closet.inventory.domain.repository;
import com.closet.inventory.domain.Shop;
import java.util.List;
import java.util.Optional;
public interface ShopRepository { List<Shop> findActive(String query); Optional<Shop> findById(Long id); Shop save(Shop shop); }