package com.closet.inventory.domain;

public record ShopOwner(Long id, Long shopId, String name, String email, String passwordHash) {}