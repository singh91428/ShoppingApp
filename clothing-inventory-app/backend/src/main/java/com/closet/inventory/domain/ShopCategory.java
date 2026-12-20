package com.closet.inventory.domain;

public enum ShopCategory {
    CARPENTER("Carpenter"), PAINT_SHOP("Paint shop"), PETROL_PUMP("Petrol pump"),
    TILES_SHOP("Tiles shop"), ELECTRIC_SHOP("Electric shop"), CLOTHING("Clothing"), OTHER("Other");
    private final String label;
    ShopCategory(String label) { this.label = label; }
    public String label() { return label; }
}