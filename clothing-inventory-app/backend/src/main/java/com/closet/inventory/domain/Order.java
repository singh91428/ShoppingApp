package com.closet.inventory.domain;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Order(Long id, String orderNumber, Long shopId, String customerName, String phone,
                    String fulfillment, String address, String paymentMethod, String status,
                    BigDecimal total, Instant createdAt, List<Line> lines) {
    public Order { lines = List.copyOf(lines); }
    public record Line(Long productId, String productName, String sku, int quantity,
                       BigDecimal unitPrice, BigDecimal discountPercent, BigDecimal lineTotal) {}
}