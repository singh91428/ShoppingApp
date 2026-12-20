package com.closet.inventory.infrastructure.persistence;
import com.closet.inventory.domain.Order;
import com.closet.inventory.domain.repository.OrderRepository;
import com.closet.inventory.infrastructure.persistence.jpa.OrderJpaRepository;
import org.springframework.stereotype.Repository;
import java.util.ArrayList;
@Repository
public class OrderJpaAdapter implements OrderRepository {
    private final OrderJpaRepository repo;
    public OrderJpaAdapter(OrderJpaRepository repo) { this.repo=repo; }
    public Order save(Order order) { OrderRecord r=new OrderRecord();r.orderNumber=order.orderNumber();r.shopId=order.shopId();r.customerName=order.customerName();r.phone=order.phone();r.fulfillment=order.fulfillment();r.address=order.address();r.paymentMethod=order.paymentMethod();r.status=order.status();r.total=order.total();r.createdAt=order.createdAt();for(Order.Line l:order.lines()){OrderLineRecord x=new OrderLineRecord();x.productId=l.productId();x.productName=l.productName();x.sku=l.sku();x.quantity=l.quantity();x.unitPrice=l.unitPrice();x.discountPercent=l.discountPercent();x.lineTotal=l.lineTotal();r.lines.add(x);}OrderRecord saved=repo.saveAndFlush(r);return new Order(saved.id,saved.orderNumber,saved.shopId,saved.customerName,saved.phone,saved.fulfillment,saved.address,saved.paymentMethod,saved.status,saved.total,saved.createdAt,order.lines()); }
}