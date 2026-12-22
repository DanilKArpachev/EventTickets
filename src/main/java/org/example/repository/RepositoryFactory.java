package org.example.repository;

import org.example.repository.postgres.PgEventRepository;
import org.example.repository.postgres.PgOrderRepository;
import org.example.repository.postgres.PgSeatRepository;
import org.example.repository.postgres.PgVenueRepository;

/** Одно место, где выбирается реализация хранилища (сейчас PostgreSQL). */
public final class RepositoryFactory {

    private RepositoryFactory() {}

    public static VenueRepository venues() { return new PgVenueRepository(); }
    public static EventRepository events() { return new PgEventRepository(); }
    public static SeatRepository seats() { return new PgSeatRepository(); }
    public static OrderRepository orders() { return new PgOrderRepository(); }
}
