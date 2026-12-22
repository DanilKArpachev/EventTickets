package org.example.model.discount;

import java.math.BigDecimal;

/** Компании от 4 человек −15%. */
public class GroupDiscount implements DiscountStrategy {
    @Override public String getName() { return "Для компании −15%"; }
    @Override public BigDecimal apply(BigDecimal price) { return price.multiply(new BigDecimal("0.85")); }
    @Override public int getMinTickets() { return 4; }
}
