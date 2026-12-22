package org.example.model;

public enum EventType {
    CONCERT("Концерт"), STANDUP("Стендап"), FESTIVAL("Фестиваль");

    private final String title;

    EventType(String title) { this.title = title; }

    @Override
    public String toString() { return title; }
}
