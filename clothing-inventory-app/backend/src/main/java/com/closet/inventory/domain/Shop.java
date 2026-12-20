package com.closet.inventory.domain;

import java.util.List;

public record Shop(Long id, String name, ShopCategory category, String description, String town,
                   String address, String phone, String openingTime, String closingTime, String imageUrl,
                   List<String> images) {
    public Shop { images = images == null ? List.of() : List.copyOf(images); }
    public Shop withImages(List<String> nextImages) {
        return new Shop(id, name, category, description, town, address, phone, openingTime, closingTime,
                nextImages == null || nextImages.isEmpty() ? null : nextImages.get(0), nextImages);
    }
}
