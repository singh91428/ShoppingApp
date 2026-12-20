package com.closet.inventory.infrastructure.persistence;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
@Entity @Table(name="customer_orders")
public class OrderRecord {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) public Long id;
    @Column(nullable=false,unique=true,length=30) public String orderNumber;
    @Column(nullable=false) public Long shopId;
    @Column(nullable=false,length=140) public String customerName;
    @Column(nullable=false,length=40) public String phone;
    @Column(nullable=false,length=20) public String fulfillment;
    @Column(length=400) public String address;
    @Column(nullable=false,length=40) public String paymentMethod;
    @Column(nullable=false,length=24) public String status;
    @Column(nullable=false,precision=12,scale=2) public BigDecimal total;
    @Column(nullable=false) public Instant createdAt;
    @ElementCollection(fetch=FetchType.EAGER) @CollectionTable(name="order_lines",joinColumns=@JoinColumn(name="order_id"))
    public List<OrderLineRecord> lines=new ArrayList<>();
}