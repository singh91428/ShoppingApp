package com.closet.inventory.infrastructure.web;

import com.closet.inventory.application.OwnerAccessHandler;
import com.closet.inventory.domain.Shop;
import com.closet.inventory.domain.ShopOwner;
import com.closet.inventory.domain.repository.ShopRepository;
import com.closet.inventory.infrastructure.security.ShopPhotoStorage;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/owner/shop/images")
public class OwnerShopPhotoController {
    private final OwnerAccessHandler owners;
    private final ShopRepository shops;
    private final ShopPhotoStorage storage;

    public OwnerShopPhotoController(OwnerAccessHandler owners, ShopRepository shops, ShopPhotoStorage storage) {
        this.owners=owners; this.shops=shops; this.storage=storage;
    }

    public record RemoveImage(@NotBlank String imageUrl) {}

    @PostMapping(consumes="multipart/form-data")
    public Shop upload(@RequestPart("images") List<MultipartFile> files, HttpSession session) {
        ShopOwner owner=current(session);
        Shop shop=shops.findById(owner.shopId()).orElseThrow(() -> new IllegalArgumentException("Shop not found"));
        if (shop.images().size()+files.size()>20) throw new IllegalArgumentException("A shop can have up to 20 images; remove an image before adding more");
        List<String> urls=storage.save(shop.id(),files);
        try { return owners.addShopImages(shop.id(),urls); }
        catch (RuntimeException error) { urls.forEach(url -> storage.delete(shop.id(),url)); throw error; }
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void remove(@Valid @RequestBody RemoveImage request, HttpSession session) {
        ShopOwner owner=current(session);
        Shop shop=shops.findById(owner.shopId()).orElseThrow(() -> new IllegalArgumentException("Shop not found"));
        if (!shop.images().contains(request.imageUrl())) throw new IllegalArgumentException("Image does not belong to your shop");
        owners.removeShopImage(shop.id(),request.imageUrl());
        storage.delete(shop.id(),request.imageUrl());
    }

    private ShopOwner current(HttpSession session) { return OwnerAccessController.current(session,owners); }
}
