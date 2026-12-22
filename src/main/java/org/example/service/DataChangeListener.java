package org.example.service;

/** Паттерн OBSERVER: подписчик, которому сообщают об изменении данных. */
@FunctionalInterface
public interface DataChangeListener {
    void onDataChanged();
}
