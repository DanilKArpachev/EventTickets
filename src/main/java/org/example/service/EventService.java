package org.example.service;

import org.example.exception.ValidationException;
import org.example.model.Event;
import org.example.model.EventType;
import org.example.model.Venue;
import org.example.repository.EventRepository;
import org.example.repository.VenueRepository;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

/** Афиша: кэш ивентов, поиск, фильтры и CRUD с проверками (CRUD нужен для админ-панели). */
public class EventService extends ObservableService {

    private final EventRepository events;
    private final VenueRepository venues;

    // Кэш «ID → ивент». volatile + замена целиком: окно никогда не увидит наполовину загруженный список
    private volatile Map<Integer, Event> cache = Map.of();

    public EventService(EventRepository events, VenueRepository venues) {
        this.events = events;
        this.venues = venues;
    }

    public void reload() throws SQLException {
        Map<Integer, Event> fresh = new LinkedHashMap<>();
        for (Event event : events.findAll()) {
            fresh.put(event.getId(), event);
        }
        cache = fresh;
        notifyListeners();
    }

    public Event findById(int id) { return cache.get(id); }

    public List<Event> getAll() { return new ArrayList<>(cache.values()); }

    /** Set убирает повторы, TreeSet сортирует города по алфавиту. */
    public Set<String> getCities() {
        Set<String> cities = new TreeSet<>();
        for (Event event : cache.values()) {
            cities.add(event.getVenue().getCity());
        }
        return cities;
    }

    /** Будущие ивенты с учётом фильтров. type и city: null — любые. */
    public List<Event> search(String text, EventType type, String city, EventSort sort) {
        String query = text == null ? "" : text.trim().toLowerCase();
        List<Event> result = new ArrayList<>();
        for (Event event : cache.values()) {
            if (!event.isStarted()
                    && event.getTitle().toLowerCase().contains(query)
                    && (type == null || event.getType() == type)
                    && (city == null || event.getVenue().getCity().equals(city))) {
                result.add(event);
            }
        }
        result.sort(sort.comparator());
        return result;
    }

    public List<Venue> getVenues() throws SQLException { return venues.findAll(); }

    public void add(Event event) throws ValidationException, SQLException {
        validate(event);
        events.add(event);
        reload();
    }

    public void update(Event event) throws ValidationException, SQLException {
        validate(event);
        events.update(event);
        reload();
    }

    public void delete(int id) throws ValidationException, SQLException {
        try {
            events.delete(id);
        } catch (SQLException e) {
            if ("23503".equals(e.getSQLState())) {   // нарушение внешнего ключа
                throw new ValidationException("На этот ивент уже покупали билеты, удалить его нельзя.");
            }
            throw e;
        }
        reload();
    }

    private void validate(Event event) throws ValidationException {
        if (event.getTitle() == null || event.getTitle().isBlank()) {
            throw new ValidationException("Введите название ивента.");
        }
        if (event.getVenue() == null) {
            throw new ValidationException("Выберите площадку.");
        }
        if (event.getDate() == null || event.isStarted()) {
            throw new ValidationException("Дата ивента должна быть в будущем.");
        }
        if (event.getBasePrice() == null || event.getBasePrice().compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException("Цена должна быть больше нуля.");
        }
    }
}
