package com.closet.inventory.infrastructure.persistence;

import com.closet.inventory.domain.ShopLicense;
import com.closet.inventory.domain.repository.ShopLicenseRepository;
import com.closet.inventory.infrastructure.persistence.jpa.ShopLicenseJpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public class ShopLicenseJpaAdapter implements ShopLicenseRepository {
    private final ShopLicenseJpaRepository repo;
    public ShopLicenseJpaAdapter(ShopLicenseJpaRepository repo) { this.repo=repo; }
    public Optional<ShopLicense> findByShopId(Long shopId) { return repo.findById(shopId).map(this::map); }
    public ShopLicense save(ShopLicense license) {
        ShopLicenseRecord record=repo.findById(license.shopId()).orElseGet(ShopLicenseRecord::new);
        record.shopId=license.shopId();record.expiresOn=license.expiresOn();record.price=license.price();record.active=license.active();
        return map(repo.saveAndFlush(record));
    }
    private ShopLicense map(ShopLicenseRecord r) { return new ShopLicense(r.shopId,r.expiresOn,r.price,r.active); }
}
