package com.closet.inventory.domain;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ShopLicense(Long shopId, LocalDate expiresOn, BigDecimal price, boolean active) {
    public static ShopLicense pending(Long shopId) { return new ShopLicense(shopId, null, BigDecimal.ZERO, false); }
    public ShopLicense renewOneYear(LocalDate today) {
        LocalDate base=expiresOn!=null&&expiresOn.isAfter(today)?expiresOn:today;
        return new ShopLicense(shopId,base.plusYears(1),price,true);
    }
}
