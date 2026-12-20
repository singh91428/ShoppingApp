package com.closet.inventory.infrastructure.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Embeddable
public class OrderLineRecord {
    @Column(name="product_id",nullable=false) public Long productId;
    @Column(name="product_name",nullable=false,length=160) public String productName;
    @Column(nullable=false,length=80) public String sku;
    @Column(nullable=false) public int quantity;
    @Column(name="unit_price",nullable=false,precision=12,scale=2) public BigDecimal unitPrice;
    @Column(name="discount_percent",nullable=false,precision=5,scale=2) public BigDecimal discountPercent;
    @Column(name="line_total",nullable=false,precision=12,scale=2) public BigDecimal lineTotal;
}