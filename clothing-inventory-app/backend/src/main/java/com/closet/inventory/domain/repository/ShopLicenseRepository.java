package com.closet.inventory.domain.repository;

import com.closet.inventory.domain.ShopLicense;
import java.util.Optional;

public interface ShopLicenseRepository {
    Optional<ShopLicense> findByShopId(Long shopId);
    ShopLicense save(ShopLicense license);
}
