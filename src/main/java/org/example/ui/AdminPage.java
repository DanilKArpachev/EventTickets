package org.example.ui;

import org.example.exception.ValidationException;
import org.example.model.Event;
import org.example.model.EventFactory;
import org.example.model.EventType;
import org.example.model.Venue;
import org.example.service.EventService;
import org.example.thread.Background;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/** Админ-панель: таблица ивентов и кнопки Add / Edit / Delete. */
public class AdminPage extends Page {

    private static final DateTimeFormatter FORM_DATE = DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm");

    private final EventService eventService;
    private final JLabel status = Theme.label(" ", 14, false, Theme.MUTED);
    private List<Event> rows = List.of();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"ID", "Тип", "Название", "Площадка", "Дата", "Базовая цена"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }   // менять только через диалог
    };
    private final JTable table = new JTable(model);
    private final CardLayout cards = new CardLayout();
    private final JPanel tableSlot = new JPanel(cards);
    private final JPanel emptyBox = Theme.emptyBox(
            "Ивентов пока нет. Добавьте первый через кнопку «Добавить».");

    public AdminPage(EventService eventService) {
        this.eventService = eventService;
        // Оповещение приходит из фонового потока, а окно меняем только в потоке интерфейса
        eventService.addListener(() -> SwingUtilities.invokeLater(this::refreshTable));

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(Theme.heading("Управление ивентами"), BorderLayout.WEST);
        top.add(status, BorderLayout.EAST);
        add(top, BorderLayout.NORTH);

        int[] widths = {60, 110, 260, 240, 160, 140};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        tableSlot.add(Theme.scrollTable(table), "table");
        tableSlot.add(emptyBox, "empty");
        cards.show(tableSlot, "table");
        add(tableSlot, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        bottom.setOpaque(false);
        JButton add = Theme.primary("Добавить");
        JButton edit = Theme.secondary("Изменить");
        JButton delete = Theme.secondary("Удалить");
        add.addActionListener(e -> openDialog(null));
        edit.addActionListener(e -> {
            Event picked = selected();
            if (picked != null) openDialog(picked);
        });
        delete.addActionListener(e -> deleteSelected());
        bottom.add(add);
        bottom.add(edit);
        bottom.add(delete);
        this.add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void onOpen() {
        status.setText("Загрузка…");
        Background.run(() -> { eventService.reload(); return null; }, ok -> {}, e -> {
            status.setText("Нет связи с базой");
            Theme.showError(this, e);
        });
    }

    private Event selected() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите ивент в таблице.");
            return null;
        }
        return rows.get(row);
    }

    private void refreshTable() {
        rows = eventService.getAll();
        model.setRowCount(0);
        for (Event e : rows) {
            model.addRow(new Object[]{e.getId(), e.getType(), e.getTitle(), e.getVenue(),
                    e.getDate().format(Theme.DATE), Theme.money(e.getBasePrice())});
        }
        status.setText("Ивентов: " + rows.size());
        cards.show(tableSlot, rows.isEmpty() ? "empty" : "table");
    }

    private void deleteSelected() {
        Event picked = selected();
        if (picked == null) return;
        int answer = JOptionPane.showConfirmDialog(this,
                "Удалить ивент «" + picked.getTitle() + "»?",
                "Удаление", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        Background.run(() -> { eventService.delete(picked.getId()); return null; },
                ok -> {}, e -> Theme.showError(this, e));
    }

    /** edited == null — создаём новый, иначе редактируем существующий (площадку менять нельзя). */
    private void openDialog(Event edited) {
        Background.run(eventService::getVenues, venues -> showDialog(edited, venues),
                e -> Theme.showError(this, e));
    }

    private void showDialog(Event edited, List<Venue> venues) {
        JTextField titleField = Theme.field(28);
        JTextField descField = Theme.field(28);
        JComboBox<EventType> typeBox = Theme.combo();
        for (EventType t : EventType.values()) typeBox.addItem(t);
        JComboBox<Venue> venueBox = Theme.combo();
        for (Venue v : venues) venueBox.addItem(v);
        JTextField dateField = Theme.field(16);
        JTextField priceField = Theme.field(10);

        if (edited != null) {
            titleField.setText(edited.getTitle());
            descField.setText(edited.getDescription());
            typeBox.setSelectedItem(edited.getType());
            venueBox.setSelectedItem(edited.getVenue());
            venueBox.setEnabled(false);   // площадку менять нельзя: места уже созданы под её размер
            dateField.setText(edited.getDate().format(FORM_DATE));
            priceField.setText(edited.getBasePrice().toPlainString());
        } else {
            dateField.setText(LocalDateTime.now().plusDays(7).withMinute(0).withSecond(0).withNano(0).format(FORM_DATE));
        }

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Theme.SURFACE);
        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(6, 6, 6, 6);
        c.anchor = GridBagConstraints.WEST;
        addRow(form, c, 0, "Название", titleField);
        addRow(form, c, 1, "Описание", descField);
        addRow(form, c, 2, "Тип", typeBox);
        addRow(form, c, 3, "Площадка", venueBox);
        addRow(form, c, 4, "Дата (дд.мм.гггг чч:мм)", dateField);
        addRow(form, c, 5, "Базовая цена", priceField);

        String title = edited == null ? "Новый ивент" : "Изменить ивент";
        int ok = JOptionPane.showConfirmDialog(this, form, title,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (ok != JOptionPane.OK_OPTION) return;

        try {
            LocalDateTime date = LocalDateTime.parse(dateField.getText().trim(), FORM_DATE);
            BigDecimal price = new BigDecimal(priceField.getText().trim());
            Venue venue = edited == null ? (Venue) venueBox.getSelectedItem() : edited.getVenue();
            EventType type = (EventType) typeBox.getSelectedItem();
            int id = edited == null ? 0 : edited.getId();
            Event built = EventFactory.create(type, id, titleField.getText().trim(),
                    descField.getText().trim(), venue, date, price);
            Background.run(() -> {
                if (edited == null) eventService.add(built);
                else eventService.update(built);
                return null;
            }, okay -> {}, e -> {
                Theme.showError(this, e);
                showDialog(edited, venues);   // чтобы не терять введённые данные
            });
        } catch (DateTimeParseException e) {
            Theme.showError(this, new ValidationException("Дата должна быть в формате дд.мм.гггг чч:мм."));
            showDialog(edited, venues);
        } catch (NumberFormatException e) {
            Theme.showError(this, new ValidationException("Цена должна быть числом."));
            showDialog(edited, venues);
        }
    }

    private static void addRow(JPanel form, GridBagConstraints c, int y, String label, JComponent field) {
        c.gridx = 0; c.gridy = y; c.weightx = 0;
        form.add(Theme.label(label, 14, false, Theme.MUTED), c);
        c.gridx = 1; c.weightx = 1; c.fill = GridBagConstraints.HORIZONTAL;
        form.add(field, c);
        c.fill = GridBagConstraints.NONE;
    }
}
