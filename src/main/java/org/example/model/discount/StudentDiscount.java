package org.example.model.discount;

import java.math.BigDecimal;

/** Студентам −10%. */
public class StudentDiscount implements DiscountStrategy {
    @Override public String getName() { return "Студенческая −10%"; }
    @Override public BigDecimal apply(BigDecimal price) { return price.multiply(new BigDecimal("0.9")); }
}
