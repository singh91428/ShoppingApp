package com.closet.inventory.domain;

import java.math.BigDecimal;
import java.math.RoundingMode;

public record Money(BigDecimal amount) {
    public Money {
        if (amount == null || amount.signum() < 0) throw new IllegalArgumentException("Price must be zero or more");
        amount = amount.setScale(2, RoundingMode.HALF_UP);
    }
    public Money discountedBy(BigDecimal percent) {
        if (percent == null || percent.signum() < 0 || percent.compareTo(BigDecimal.valueOf(100)) > 0)
            throw new IllegalArgumentException("Discount must be between 0 and 100");
        return new Money(amount.multiply(BigDecimal.ONE.subtract(percent.movePointLeft(2))));
    }
}