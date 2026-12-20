package com.closet.inventory.application;

import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.ShopCategory;
import com.closet.inventory.domain.ShopLicense;
import com.closet.inventory.domain.repository.ShopLicenseRepository;
import com.closet.inventory.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class AdminShopHandler {
    private final ShopRepository shops;
    private final ShopLicenseRepository licenses;
    public AdminShopHandler(ShopRepository shops,ShopLicenseRepository licenses) { this.shops=shops;this.licenses=licenses; }

    public record ShopData(String name,ShopCategory category,String description,String town,String address,String phone,
                           String openingTime,String closingTime,LocalDate licenseExpiresOn,BigDecimal licensePrice,boolean licenseActive) {}
    public record ManagedShop(Long id,String name,ShopCategory category,String description,String town,String address,String phone,
                              String openingTime,String closingTime,List<String> images,boolean shopActive,
                              LocalDate licenseExpiresOn,BigDecimal licensePrice,boolean licenseActive) {}

    public List<ManagedShop> list() { return shops.findAll().stream().map(this::managed).toList(); }
    @Transactional public ManagedShop create(ShopData data) {
        Shop shop=shops.save(new Shop(null,data.name().trim(),data.category(),clean(data.description()),data.town().trim(),data.address().trim(),data.phone().trim(),data.openingTime(),data.closingTime(),null,List.of()));
        return writeLicense(shop,data);
    }
    @Transactional public ManagedShop update(Long id,ShopData data) {
        Shop current=shops.findAnyById(id).orElseThrow(()->new IllegalArgumentException("Shop not found"));
        Shop shop=shops.save(new Shop(current.id(),data.name().trim(),data.category(),clean(data.description()),data.town().trim(),data.address().trim(),data.phone().trim(),data.openingTime(),data.closingTime(),current.imageUrl(),current.images()));
        return writeLicense(shop,data);
    }
    @Transactional public void delete(Long id) {
        if(shops.findAnyById(id).isEmpty())throw new IllegalArgumentException("Shop not found");
        shops.deactivate(id);
    }
    @Transactional public ManagedShop renew(Long id) {
        Shop shop=shops.findAnyById(id).orElseThrow(()->new IllegalArgumentException("Shop not found"));
        ShopLicense current=licenses.findByShopId(id).orElse(ShopLicense.pending(id));
        return managed(shop,licenses.save(current.renewOneYear(LocalDate.now())));
    }
    private ManagedShop writeLicense(Shop shop,ShopData data) {
        BigDecimal price=data.licensePrice()==null?BigDecimal.ZERO:data.licensePrice();
        if(price.signum()<0)throw new IllegalArgumentException("License price cannot be negative");
        ShopLicense license=licenses.save(new ShopLicense(shop.id(),data.licenseExpiresOn(),price,data.licenseActive()));
        return managed(shop,license);
    }
    private ManagedShop managed(Shop shop) {
        return managed(shop,licenses.findByShopId(shop.id()).orElse(ShopLicense.pending(shop.id())));
    }
    private ManagedShop managed(Shop shop,ShopLicense license) {
        return new ManagedShop(shop.id(),shop.name(),shop.category(),shop.description(),shop.town(),shop.address(),shop.phone(),shop.openingTime(),shop.closingTime(),shop.images(),true,license.expiresOn(),license.price(),license.active());
    }
    private String clean(String value) { return value==null||value.isBlank()?null:value.trim(); }
}
