package com.closet.inventory.application;

import com.closet.inventory.domain.Order;
import com.closet.inventory.domain.Product;
import com.closet.inventory.domain.repository.OrderRepository;
import com.closet.inventory.domain.repository.ProductRepository;
import com.closet.inventory.domain.repository.ShopRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@Service
public class PlaceOrderHandler {
    public record Request(Long shopId, String customerName, String phone, String fulfillment, String address,
                          List<RequestLine> items) {}
    public record RequestLine(Long productId, int quantity) {}
    private final ProductRepository products;
    private final ShopRepository shops;
    private final OrderRepository orders;
    public PlaceOrderHandler(ProductRepository products, ShopRepository shops, OrderRepository orders) { this.products=products; this.shops=shops; this.orders=orders; }
    @Transactional
    public Order place(Request request) {
        shops.findById(request.shopId()).orElseThrow(() -> new IllegalArgumentException("Shop not found"));
        if (request.items() == null || request.items().isEmpty()) throw new IllegalArgumentException("Add at least one item");
        if (request.customerName() == null || request.customerName().isBlank() || request.phone() == null || request.phone().isBlank()) throw new IllegalArgumentException("Name and phone are required");
        String fulfillment = "DELIVERY".equalsIgnoreCase(request.fulfillment()) ? "DELIVERY" : "PICKUP";
        if (fulfillment.equals("DELIVERY") && (request.address() == null || request.address().isBlank())) throw new IllegalArgumentException("Delivery address is required");
        Map<Long,Integer> quantities = new LinkedHashMap<>();
        for (RequestLine line : request.items()) {
            if (line.quantity() < 1 || line.quantity() > 50) throw new IllegalArgumentException("Quantity must be from 1 to 50");
            quantities.merge(line.productId(), line.quantity(), Integer::sum);
        }
        List<Order.Line> lines = new ArrayList<>(); BigDecimal total = BigDecimal.ZERO;
        for (var entry : quantities.entrySet()) {
            Product p = products.lockById(entry.getKey()).orElseThrow(() -> new IllegalArgumentException("Product not found"));
            int quantity = entry.getValue();
            if (!p.active() || !p.shopId().equals(request.shopId())) throw new IllegalArgumentException("An item is unavailable in this shop");
            if (p.stock() < quantity) throw new IllegalArgumentException("Not enough stock for " + p.name());
            BigDecimal unit = p.sellingPrice(); BigDecimal lineTotal = unit.multiply(BigDecimal.valueOf(quantity));
            lines.add(new Order.Line(p.id(), p.name(), p.sku(), quantity, unit, p.discountPercent(), lineTotal));
            total = total.add(lineTotal);
            products.save(p.withStock(p.stock() - quantity));
        }
        Order order = new Order(null, "DTG-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(), request.shopId(), request.customerName().trim(), request.phone().trim(), fulfillment, request.address(), "PAY_AT_SHOP_OR_DELIVERY", "PLACED", total, Instant.now(), lines);
        return orders.save(order);
    }
}