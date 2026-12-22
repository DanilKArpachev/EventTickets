package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Концерт: чем ближе к сцене, тем дороже. */
public class Concert extends Event {

    public Concert(int id, String title, String description, Venue venue,
                   LocalDateTime date, BigDecimal basePrice) {
        super(id, title, description, venue, date, basePrice);
    }

    @Override
    public EventType getType() { return EventType.CONCERT; }

    @Override
    protected BigDecimal priceFactor(int row) {
        if (row <= 2) return new BigDecimal("1.5");   // VIP
        if (row <= 5) return BigDecimal.ONE;
        return new BigDecimal("0.7");
    }

    @Override
    public String getPriceRule() { return "Ряды 1–2: +50%, с 6-го ряда: −30%"; }
}
