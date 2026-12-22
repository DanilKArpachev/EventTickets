package org.example.service;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/** Паттерн OBSERVER: издатель. Список потокобезопасный — оповещения приходят из фоновых потоков. */
public abstract class ObservableService {

    private final List<DataChangeListener> listeners = new CopyOnWriteArrayList<>();

    public void addListener(DataChangeListener listener) { listeners.add(listener); }

    public void removeListener(DataChangeListener listener) { listeners.remove(listener); }

    protected void notifyListeners() {
        for (DataChangeListener listener : listeners) {
            listener.onDataChanged();
        }
    }
}
