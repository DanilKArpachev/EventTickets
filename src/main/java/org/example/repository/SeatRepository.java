package org.example.repository;

import org.example.model.Seat;

import java.sql.SQLException;
import java.util.List;
import java.util.OptionalInt;

public interface SeatRepository {

    List<Seat> findByEvent(int eventId) throws SQLException;

    /**
     * Бронирует место за сессией. Возвращает, сколько секунд осталось до конца брони,
     * или пусто, если место уже занято.
     */
    OptionalInt hold(int seatId, String session, int holdSeconds) throws SQLException;

    void release(int seatId, String session) throws SQLException;

    void releaseAll(String session) throws SQLException;

    /** Освобождает все просроченные брони, возвращает их количество. */
    int releaseExpired() throws SQLException;
}
