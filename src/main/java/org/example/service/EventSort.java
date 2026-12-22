package org.example.service;

import org.example.model.Event;

import java.util.Comparator;

/** Варианты сортировки афиши. */
public enum EventSort {
    DATE("Сначала ближайшие", Comparator.comparing(Event::getDate)),
    CHEAP("Сначала дешевле", Comparator.comparing(Event::getMinPrice)),
    TITLE("По названию", Comparator.comparing(Event::getTitle, String.CASE_INSENSITIVE_ORDER));

    private final String title;
    private final Comparator<Event> comparator;

    EventSort(String title, Comparator<Event> comparator) {
        this.title = title;
        this.comparator = comparator;
    }

    public Comparator<Event> comparator() { return comparator; }

    @Override
    public String toString() { return title; }
}
