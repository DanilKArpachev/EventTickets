package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Стендап: зал маленький, дороже только первый ряд. */
public class StandUp extends Event {

    public StandUp(int id, String title, String description, Venue venue,
                   LocalDateTime date, BigDecimal basePrice) {
        super(id, title, description, venue, date, basePrice);
    }

    @Override
    public EventType getType() { return EventType.STANDUP; }

    @Override
    protected BigDecimal priceFactor(int row) {
        return row == 1 ? new BigDecimal("1.2") : BigDecimal.ONE;
    }

    @Override
    public String getPriceRule() { return "Первый ряд: +20%"; }
}
