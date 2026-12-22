package org.example.repository;

import org.example.model.Event;

import java.sql.SQLException;
import java.util.List;

public interface EventRepository {

    List<Event> findAll() throws SQLException;

    /** Добавляет ивент и сразу создаёт все места его площадки. Возвращает новый ID. */
    int add(Event event) throws SQLException;

    /** Площадку менять нельзя: места уже созданы под её размер. */
    void update(Event event) throws SQLException;

    void delete(int id) throws SQLException;
}
