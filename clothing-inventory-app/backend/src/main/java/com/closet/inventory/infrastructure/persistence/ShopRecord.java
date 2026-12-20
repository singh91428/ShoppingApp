package com.closet.inventory.infrastructure.persistence;
import jakarta.persistence.*;
@Entity @Table(name="shops")
public class ShopRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,length=140) public String name;
    @Column(nullable=false,length=40) public String category;
    @Column(length=1200) public String description;
    @Column(nullable=false,length=100) public String town;
    @Column(nullable=false,length=240) public String address;
    @Column(nullable=false,length=40) public String phone;
    @Column(length=10) public String openingTime;
    @Column(length=10) public String closingTime;
    @Column(length=1000) public String imageUrl;
    @Column(nullable=false) public boolean active=true;
}