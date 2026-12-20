package com.closet.inventory.domain.repository;
import com.closet.inventory.domain.ShopOwner;
import java.util.Optional;
public interface OwnerRepository { Optional<ShopOwner> findByEmail(String email); Optional<ShopOwner> findById(Long id); ShopOwner save(ShopOwner owner); }