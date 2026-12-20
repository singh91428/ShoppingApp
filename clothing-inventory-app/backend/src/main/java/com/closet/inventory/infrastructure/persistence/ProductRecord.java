package com.closet.inventory.infrastructure.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
@Entity @Table(name="products", uniqueConstraints=@UniqueConstraint(name="uk_shop_sku",columnNames={"shop_id","sku"}))
public class ProductRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="shop_id",nullable=false) public Long shopId;
    @Column(nullable=false,length=80) public String sku;
    @Column(nullable=false,length=160) public String name;
    @Column(nullable=false,length=100) public String category;
    @Column(length=1500) public String description;
    @Column(length=50) public String size;
    @Column(length=60) public String color;
    @Column(nullable=false,precision=12,scale=2) public BigDecimal price;
    @Column(nullable=false,precision=5,scale=2) public BigDecimal discountPercent=BigDecimal.ZERO;
    @Column(nullable=false) public int stock;
    @Column(length=1500) public String imageUrl;
    @Column(nullable=false) public boolean active=true;
    @Version public Long version;
}