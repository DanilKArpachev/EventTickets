package org.example.ui;

import org.example.model.Event;
import org.example.model.EventType;
import org.example.service.BookingService;
import org.example.service.EventService;
import org.example.service.EventSort;
import org.example.thread.Background;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.List;

/** Афиша: широкий баннер ближайшего ивента, фильтры и карточки. */
public class EventsPage extends Page {

    private static final String ANY_TYPE = "Все категории";
    private static final String ANY_CITY = "Все города";
    private static final int COLUMNS = 3;

    private final EventService eventService;
    private final BookingService bookingService;

    private final JTextField searchField = Theme.field(18);
    private final JComboBox<Object> typeBox = Theme.combo();
    private final JComboBox<String> cityBox = Theme.combo();
    private final JComboBox<EventSort> sortBox = Theme.combo();
    private final JPanel bannerSlot = new JPanel(new BorderLayout());
    private final JPanel grid = new JPanel(new GridLayout(0, COLUMNS, 18, 18));
    private final JLabel status = Theme.label(" ", 14, false, Theme.MUTED);
    private boolean updatingFilters;

    public EventsPage(EventService eventService, BookingService bookingService) {
        this.eventService = eventService;
        this.bookingService = bookingService;
        // Оповещение приходит из фонового потока, а окно меняем только в потоке интерфейса
        eventService.addListener(() -> SwingUtilities.invokeLater(this::onEventsChanged));

        typeBox.addItem(ANY_TYPE);
        for (EventType type : EventType.values()) typeBox.addItem(type);
        cityBox.addItem(ANY_CITY);
        for (EventSort sort : EventSort.values()) sortBox.addItem(sort);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filters.setOpaque(false);
        filters.add(Theme.label("Поиск", 14, false, Theme.MUTED));
        filters.add(searchField);
        filters.add(typeBox);
        filters.add(cityBox);
        filters.add(sortBox);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(filters, BorderLayout.WEST);
        top.add(status, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        bannerSlot.setOpaque(false);
        bannerSlot.setBorder(new EmptyBorder(0, 0, 18, 0));

        grid.setOpaque(false);
        JPanel gridWrap = new JPanel(new BorderLayout());   // не даёт карточкам растягиваться по высоте
        gridWrap.setBackground(Theme.BACKGROUND);
        gridWrap.add(grid, BorderLayout.NORTH);

        JPanel holder = new JPanel(new BorderLayout());
        holder.setBackground(Theme.BACKGROUND);
        holder.add(bannerSlot, BorderLayout.NORTH);
        holder.add(gridWrap, BorderLayout.CENTER);

        JScrollPane scroll = new JScrollPane(holder, JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED,
                JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(18);
        add(scroll, BorderLayout.CENTER);

        typeBox.addActionListener(e -> showEvents());
        cityBox.addActionListener(e -> showEvents());
        sortBox.addActionListener(e -> showEvents());
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { showEvents(); }
            @Override public void removeUpdate(DocumentEvent e) { showEvents(); }
            @Override public void changedUpdate(DocumentEvent e) { showEvents(); }
        });
    }

    @Override
    public void onOpen() {
        status.setText("Загрузка…");
        Background.run(() -> { eventService.reload(); return null; }, ok -> {}, e -> {
            status.setText("Нет связи с базой");
            Theme.showError(this, e);
        });
    }

    private void onEventsChanged() {
        updatingFilters = true;
        Object city = cityBox.getSelectedItem();
        cityBox.removeAllItems();
        cityBox.addItem(ANY_CITY);
        for (String name : eventService.getCities()) cityBox.addItem(name);
        cityBox.setSelectedItem(city);
        updatingFilters = false;
        showEvents();
    }

    private void showEvents() {
        if (updatingFilters) return;
        EventType type = typeBox.getSelectedItem() instanceof EventType t ? t : null;
        String city = cityBox.getSelectedIndex() <= 0 ? null : (String) cityBox.getSelectedItem();
        List<Event> found = eventService.search(searchField.getText(), type, city,
                (EventSort) sortBox.getSelectedItem());

        Event featured = null;
        bannerSlot.removeAll();
        if (!isFiltered()) {
            List<Event> byDate = eventService.search("", null, null, EventSort.DATE);
            if (!byDate.isEmpty()) {
                featured = byDate.get(0);
                final Event banner = featured;
                bannerSlot.add(new FeaturedBanner(banner, () -> openSeatMap(banner)));
            }
        }
        bannerSlot.setVisible(featured != null);

        grid.removeAll();
        int shown = 0;
        for (Event event : found) {
            if (event.equals(featured)) continue;    // не повторяем ивент из баннера
            grid.add(new EventCard(event, () -> openSeatMap(event)));
            shown++;
        }
        for (int i = shown; i < COLUMNS; i++) {
            grid.add(Box.createGlue());   // чтобы одна карточка не растянулась на всю ширину
        }
        status.setText(found.isEmpty() ? "Ничего не нашлось, измените фильтры" : "Ивентов: " + found.size());
        bannerSlot.revalidate();
        bannerSlot.repaint();
        grid.revalidate();
        grid.repaint();
    }

    /** Поиск, категория или город заданы — значит пользователь фильтрует, баннер прячем. */
    private boolean isFiltered() {
        return !searchField.getText().isBlank()
                || typeBox.getSelectedIndex() > 0
                || cityBox.getSelectedIndex() > 0;
    }

    private void openSeatMap(Event event) {
        new SeatMapDialog(SwingUtilities.getWindowAncestor(this), event, bookingService).setVisible(true);
    }
}
