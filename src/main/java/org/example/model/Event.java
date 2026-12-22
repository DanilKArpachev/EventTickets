package org.example.model;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * АБСТРАКЦИЯ: «ивент вообще». Создать его через new нельзя — только Concert, StandUp или Festival.
 * ПОЛИМОРФИЗМ: каждый наследник сам решает, сколько стоит место (priceFactor).
 * АГРЕГАЦИЯ: ивент ссылается на площадку, но площадка существует и без него.
 */
public abstract class Event extends BaseEntity {

    private final String title;
    private final String description;
    private final Venue venue;
    private final LocalDateTime date;
    private final BigDecimal basePrice;

    protected Event(int id, String title, String description, Venue venue,
                    LocalDateTime date, BigDecimal basePrice) {
        super(id);
        this.title = title;
        this.description = description;
        this.venue = venue;
        this.date = date;
        this.basePrice = basePrice;
    }

    public abstract EventType getType();

    /** Во сколько раз цена места в этом ряду отличается от базовой. */
    protected abstract BigDecimal priceFactor(int row);

    /** Короткое объяснение правила цены — показываем покупателю. */
    public abstract String getPriceRule();

    public final BigDecimal calculatePrice(int row) {
        return basePrice.multiply(priceFactor(row)).setScale(0, RoundingMode.HALF_UP);
    }

    public BigDecimal getMinPrice() {
        BigDecimal min = calculatePrice(1);
        for (int row = 2; row <= venue.getRows(); row++) {
            min = min.min(calculatePrice(row));
        }
        return min;
    }

    public boolean isStarted() {
        return !date.isAfter(LocalDateTime.now());
    }

    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public Venue getVenue() { return venue; }
    public LocalDateTime getDate() { return date; }
    public BigDecimal getBasePrice() { return basePrice; }

    @Override
    public String toString() { return title; }
}
