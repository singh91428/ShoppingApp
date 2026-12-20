package com.closet.inventory.application;

import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.ShopCategory;
import com.closet.inventory.domain.ShopOwner;
import com.closet.inventory.domain.repository.OwnerRepository;
import com.closet.inventory.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;

@Service
public class OwnerAccessHandler {
    private final OwnerRepository owners;
    private final ShopRepository shops;
    private final PasswordHasher hasher;
    public OwnerAccessHandler(OwnerRepository owners, ShopRepository shops, PasswordHasher hasher) {
        this.owners = owners; this.shops = shops; this.hasher = hasher;
    }
    @Transactional
    public ShopOwner register(String name, String email, String password, String shopName, ShopCategory category,
                              String description, String town, String address, String phone,
                              String opening, String closing, String imageUrl) {
        String normalized = email.trim().toLowerCase();
        if (owners.findByEmail(normalized).isPresent()) throw new IllegalArgumentException("An owner account already exists for this email");
        if (password.length() < 10) throw new IllegalArgumentException("Use a password with at least 10 characters");
        List<String> initialImages = imageUrl == null || imageUrl.isBlank() ? List.of() : List.of(imageUrl.trim());
        Shop shop = shops.save(new Shop(null, shopName.trim(), category, description, town.trim(), address.trim(), phone.trim(), opening, closing, imageUrl, initialImages));
        return owners.save(new ShopOwner(null, shop.id(), name.trim(), normalized, hasher.hash(password)));
    }
    public ShopOwner login(String email, String password) {
        ShopOwner owner = owners.findByEmail(email.trim().toLowerCase()).orElseThrow(() -> new IllegalArgumentException("Email or password is incorrect"));
        if (!hasher.matches(password, owner.passwordHash())) throw new IllegalArgumentException("Email or password is incorrect");
        return owner;
    }
    public ShopOwner byId(Long id) { return owners.findById(id).orElseThrow(() -> new IllegalArgumentException("Owner session expired")); }
    @Transactional public Shop addShopImages(Long shopId, List<String> imageUrls) {
        Shop shop=shops.findById(shopId).orElseThrow(() -> new IllegalArgumentException("Shop not found"));
        if(shop.images().size()+imageUrls.size()>20) throw new IllegalArgumentException("A shop can have up to 20 images");
        List<String> next=new java.util.ArrayList<>(shop.images());next.addAll(imageUrls);
        return shops.save(shop.withImages(next));
    }
    @Transactional public Shop removeShopImage(Long shopId, String imageUrl) {
        Shop shop=shops.findById(shopId).orElseThrow(() -> new IllegalArgumentException("Shop not found"));
        List<String> next=new java.util.ArrayList<>(shop.images());next.remove(imageUrl);
        return shops.save(shop.withImages(next));
    }
}
