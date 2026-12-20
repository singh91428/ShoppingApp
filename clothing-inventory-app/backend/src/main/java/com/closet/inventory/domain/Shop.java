package com.closet.inventory.domain;

public record Shop(Long id, String name, ShopCategory category, String description, String town,
                   String address, String phone, String openingTime, String closingTime, String imageUrl) {}