package com.closet.inventory.infrastructure.persistence.jpa;

import com.closet.inventory.infrastructure.persistence.ShopLicenseRecord;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ShopLicenseJpaRepository extends JpaRepository<ShopLicenseRecord,Long> {}
