package org.example.model.discount;

import java.math.BigDecimal;

public class NoDiscount implements DiscountStrategy {
    @Override public String getName() { return "Без скидки"; }
    @Override public BigDecimal apply(BigDecimal price) { return price; }
}
