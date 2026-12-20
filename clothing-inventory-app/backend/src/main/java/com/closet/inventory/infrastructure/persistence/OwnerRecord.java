package com.closet.inventory.infrastructure.persistence;
import jakarta.persistence.*;
@Entity @Table(name="shop_owners",uniqueConstraints=@UniqueConstraint(name="uk_owner_email",columnNames="email"))
public class OwnerRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(name="shop_id",nullable=false,unique=true) public Long shopId;
    @Column(nullable=false,length=120) public String name;
    @Column(nullable=false,length=240) public String email;
    @Column(nullable=false,length=300) public String passwordHash;
}