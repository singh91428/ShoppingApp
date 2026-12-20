package com.closet.inventory.infrastructure.persistence;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name="shop_licenses")
public class ShopLicenseRecord {
    @Id public Long shopId;
    public LocalDate expiresOn;
    @Column(nullable=false,precision=12,scale=2) public BigDecimal price=BigDecimal.ZERO;
    @Column(nullable=false) public boolean active;
}
