package org.example.model.discount;

import java.math.BigDecimal;

/** Паттерн STRATEGY: способ расчёта скидки. Новая скидка = новый класс. */
public interface DiscountStrategy {

    String getName();

    BigDecimal apply(BigDecimal price);

    /** Минимум билетов в заказе, при котором скидка действует. */
    default int getMinTickets() { return 1; }
}
