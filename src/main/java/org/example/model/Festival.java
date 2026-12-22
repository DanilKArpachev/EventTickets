package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Фестиваль: все места по одной цене, но заранее дешевле. */
public class Festival extends Event {

    public Festival(int id, String title, String description, Venue venue,
                    LocalDateTime date, BigDecimal basePrice) {
        super(id, title, description, venue, date, basePrice);
    }

    @Override
    public EventType getType() { return EventType.FESTIVAL; }

    @Override
    protected BigDecimal priceFactor(int row) {
        boolean early = LocalDateTime.now().plusDays(30).isBefore(getDate());
        return early ? new BigDecimal("0.8") : BigDecimal.ONE;
    }

    @Override
    public String getPriceRule() { return "Раньше чем за 30 дней: −20%"; }
}
