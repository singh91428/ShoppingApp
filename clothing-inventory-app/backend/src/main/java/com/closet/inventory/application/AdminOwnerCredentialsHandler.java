package com.closet.inventory.application;

import com.closet.inventory.domain.ShopOwner;
import com.closet.inventory.domain.repository.OwnerRepository;
import com.closet.inventory.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Service
public class AdminOwnerCredentialsHandler {
    private final OwnerRepository owners;
    private final ShopRepository shops;
    private final PasswordHasher hasher;

    public AdminOwnerCredentialsHandler(OwnerRepository owners, ShopRepository shops, PasswordHasher hasher) {
        this.owners = owners;
        this.shops = shops;
        this.hasher = hasher;
    }

    public record OwnerAccess(Long id, Long shopId, String name, String email) {}

    @Transactional(readOnly = true)
    public OwnerAccess find(Long shopId) {
        if (shops.findAnyById(shopId).isEmpty()) throw new IllegalArgumentException("Shop not found");
        return owners.findByShopId(shopId).map(this::view).orElse(null);
    }

    @Transactional
    public OwnerAccess save(Long shopId, String name, String email, String password) {
        if (shops.findAnyById(shopId).isEmpty()) throw new IllegalArgumentException("Shop not found");
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Owner name is required");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Owner email is required");

        String normalizedEmail = email.trim().toLowerCase(Locale.ROOT);
        ShopOwner current = owners.findByShopId(shopId).orElse(null);
        ShopOwner emailOwner = owners.findByEmail(normalizedEmail).orElse(null);
        if (emailOwner != null && (current == null || !emailOwner.id().equals(current.id()))) {
            throw new IllegalArgumentException("This email is already linked to another shop owner");
        }
        boolean setPassword = password != null && !password.isBlank();
        if (current == null && !setPassword) throw new IllegalArgumentException("Set a password to create this owner login");
        if (setPassword && password.length() < 10) throw new IllegalArgumentException("Use a password with at least 10 characters");

        String passwordHash = setPassword ? hasher.hash(password) : current.passwordHash();
        ShopOwner saved = owners.save(new ShopOwner(current == null ? null : current.id(), shopId,
            name.trim(), normalizedEmail, passwordHash));
        return view(saved);
    }

    private OwnerAccess view(ShopOwner owner) {
        return new OwnerAccess(owner.id(), owner.shopId(), owner.name(), owner.email());
    }
}
