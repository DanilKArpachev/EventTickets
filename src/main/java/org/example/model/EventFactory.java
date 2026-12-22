package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Паттерн FACTORY: по типу из базы создаёт объект нужного класса. */
public final class EventFactory {

    private EventFactory() {}

    public static Event create(EventType type, int id, String title, String description,
                               Venue venue, LocalDateTime date, BigDecimal basePrice) {
        return switch (type) {
            case CONCERT -> new Concert(id, title, description, venue, date, basePrice);
            case STANDUP -> new StandUp(id, title, description, venue, date, basePrice);
            case FESTIVAL -> new Festival(id, title, description, venue, date, basePrice);
        };
    }
}
