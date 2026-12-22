package org.example.ui;

import org.example.exception.SeatAlreadyTakenException;
import org.example.exception.ValidationException;
import org.example.model.Event;
import org.example.model.Order;
import org.example.model.Seat;
import org.example.model.SeatStatus;
import org.example.service.BookingService;
import org.example.service.DataChangeListener;
import org.example.thread.Background;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Схема зала и покупка. Каждое открытое окно — отдельная сессия:
 * выбранное место сразу бронируется в базе, и другой покупатель видит его занятым.
 */
public class SeatMapDialog extends JDialog {

    private static final int REFRESH_MS = 5_000;

    private final Event event;
    private final BookingService bookingService;
    private final String session = UUID.randomUUID().toString();

    private final Map<Integer, SeatButton> buttons = new LinkedHashMap<>();   // ID места → кнопка
    private final Map<Integer, Seat> selected = new LinkedHashMap<>();        // выбранные места по порядку

    private final JPanel hall = new JPanel(new GridBagLayout());
    private final DefaultListModel<String> listModel = new DefaultListModel<>();
    private final JLabel timerLabel = Theme.label(" ", 14, true, Theme.ACCENT);
    private final JLabel totalLabel = Theme.label("0 ₸", 24, true, Theme.INK);
    private final JTextField nameField = Theme.field(16);
    private final JTextField emailField = Theme.field(16);
    private final JTextField phoneField = Theme.field(16);
    private final JTextField promoField = Theme.field(16);
    private final JButton buyButton = Theme.primary("Купить");

    private final Timer countdown = new Timer(1000, e -> updateCountdown());
    private final Timer refresh = new Timer(REFRESH_MS, e -> loadSeats());
    private final DataChangeListener seatListener = () -> SwingUtilities.invokeLater(this::loadSeats);
    private long holdEndsAt;      // время по System.nanoTime(), когда закончится бронь
    private boolean loading;
    private boolean busy;         // идёт запрос на бронь или покупку

    public SeatMapDialog(Window owner, Event event, BookingService bookingService) {
        super(owner, event.getTitle(), ModalityType.APPLICATION_MODAL);
        this.event = event;
        this.bookingService = bookingService;
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout(24, 16));
        root.setBackground(Theme.BACKGROUND);
        root.setBorder(new EmptyBorder(20, 24, 20, 24));
        root.add(createHeader(), BorderLayout.NORTH);
        root.add(createHall(), BorderLayout.CENTER);
        root.add(createOrderPanel(), BorderLayout.EAST);
        setContentPane(root);

        bookingService.addListener(seatListener);
        refresh.start();
        loadSeats();
        updateSummary();
        setSize(1120, 720);
        setLocationRelativeTo(owner);
    }

    // ===================== Разметка =====================

    private JComponent createHeader() {
        return new PhotoHeader();
    }

    private JComponent createHall() {
        JLabel stage = Theme.label("СЦЕНА", 14, true, Color.WHITE);
        stage.setHorizontalAlignment(SwingConstants.CENTER);
        stage.setOpaque(true);
        stage.setBackground(Theme.colorOf(event.getType()));
        stage.setBorder(new EmptyBorder(8, 0, 8, 0));

        JPanel legend = new JPanel(new FlowLayout(FlowLayout.CENTER, 18, 0));
        legend.setOpaque(false);
        legend.add(legendItem("Свободно", Theme.FREE));
        if (hasPremiumRows()) legend.add(legendItem("С наценкой", Theme.PREMIUM));
        legend.add(legendItem("Ваш выбор", Theme.SELECTED));
        legend.add(legendItem("Занято", Theme.TAKEN));

        hall.setBackground(Theme.SURFACE);
        JScrollPane scroll = new JScrollPane(hall);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));

        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setOpaque(false);
        panel.add(stage, BorderLayout.NORTH);
        panel.add(scroll, BorderLayout.CENTER);
        panel.add(legend, BorderLayout.SOUTH);
        return panel;
    }

    /** Правда, если хотя бы в одном ряду этого ивента цена выше базовой. */
    private boolean hasPremiumRows() {
        BigDecimal base = event.getBasePrice();
        for (int r = 1; r <= event.getVenue().getRows(); r++) {
            if (event.calculatePrice(r).compareTo(base) > 0) return true;
        }
        return false;
    }

    private JComponent legendItem(String text, Color color) {
        JLabel label = Theme.label(text, 13, false, Theme.INK);
        label.setIcon(new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                g.setColor(color);
                g.fillRect(x, y, 14, 14);
            }
            @Override public int getIconWidth() { return 14; }
            @Override public int getIconHeight() { return 14; }
        });
        label.setIconTextGap(6);
        return label;
    }

    private JComponent createOrderPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Theme.SURFACE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Theme.BORDER), new EmptyBorder(16, 18, 16, 18)));
        panel.setPreferredSize(new Dimension(320, 0));

        JList<String> list = new JList<>(listModel);
        list.setFont(Theme.font(14, false));
        list.setFocusable(false);
        JScrollPane listScroll = new JScrollPane(list);
        listScroll.setBorder(null);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.fill = GridBagConstraints.BOTH;
        g.weightx = 1;
        panel.add(Theme.label("Ваш заказ", 18, true, Theme.INK), g);
        panel.add(timerLabel, g);
        g.weighty = 1;
        g.insets = new Insets(8, 0, 8, 0);
        panel.add(listScroll, g);
        g.weighty = 0;
        g.insets = new Insets(0, 0, 6, 0);
        addField(panel, g, "Имя", nameField);
        addField(panel, g, "Email", emailField);
        addField(panel, g, "Телефон", phoneField);
        addField(panel, g, "Промокод (необязательно)", promoField);
        promoField.addActionListener(e -> checkPromo());
        JButton apply = Theme.secondary("Применить промокод");
        apply.addActionListener(e -> checkPromo());
        panel.add(apply, g);
        g.insets = new Insets(8, 0, 8, 0);
        panel.add(totalLabel, g);
        buyButton.addActionListener(e -> buy());
        panel.add(buyButton, g);
        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints g, String title, JTextField field) {
        JLabel label = Theme.label(title, 13, false, Theme.MUTED);
        label.setLabelFor(field);
        panel.add(label, g);
        panel.add(field, g);
    }

    // ===================== Места =====================

    private void loadSeats() {
        if (loading) return;
        loading = true;
        Background.run(() -> bookingService.getSeats(event), seats -> {
            loading = false;
            showSeats(seats);
        }, e -> {
            loading = false;
            refresh.stop();       // иначе ошибка всплывала бы каждые 5 секунд
            Theme.showError(this, e);
        });
    }

    private void showSeats(List<Seat> seats) {
        if (buttons.isEmpty()) {
            GridBagConstraints g = new GridBagConstraints();
            g.insets = new Insets(3, 3, 3, 3);
            for (Seat seat : seats) {
                g.gridy = seat.getRow();
                if (seat.getNumber() == 1) {
                    g.gridx = 0;
                    hall.add(Theme.label("Ряд " + seat.getRow(), 12, false, Theme.MUTED), g);
                }
                g.gridx = seat.getNumber();
                SeatButton button = new SeatButton(seat);
                button.addActionListener(e -> toggle(button.seat));
                buttons.put(seat.getId(), button);
                hall.add(button, g);
            }
            hall.revalidate();
        }
        for (Seat seat : seats) {
            buttons.get(seat.getId()).show(seat, selected.containsKey(seat.getId()));
        }
    }

    /** Клик по месту: свободное — забронировать, своё — отпустить. */
    private void toggle(Seat seat) {
        if (busy) return;
        if (selected.containsKey(seat.getId())) {
            setBusy(true);
            Background.run(() -> { bookingService.release(seat, session); return null; }, ok -> {
                selected.remove(seat.getId());
                finishAction();
            }, this::failAction);
        } else if (selected.size() >= BookingService.MAX_SEATS) {
            Theme.showError(this, new ValidationException(
                    "За один раз можно купить не больше " + BookingService.MAX_SEATS + " билетов."));
        } else {
            setBusy(true);
            Background.run(() -> bookingService.hold(seat, session), secondsLeft -> {
                selected.put(seat.getId(), seat);
                holdEndsAt = System.nanoTime() + secondsLeft * 1_000_000_000L;
                countdown.start();
                finishAction();
            }, this::failAction);
        }
    }

    private void finishAction() {
        setBusy(false);
        updateSummary();
        loadSeats();
    }

    private void failAction(Exception e) {
        setBusy(false);
        loadSeats();
        Theme.showError(this, e);
    }

    private void setBusy(boolean busy) {
        this.busy = busy;
        buyButton.setEnabled(!busy && !selected.isEmpty());
    }

    // ===================== Таймер брони =====================

    private void updateCountdown() {
        long left = (holdEndsAt - System.nanoTime()) / 1_000_000_000L;
        if (selected.isEmpty()) {
            countdown.stop();
            timerLabel.setText(" ");
        } else if (left > 0) {
            timerLabel.setText(String.format("Бронь держится ещё %d:%02d", left / 60, left % 60));
        } else if (!busy) {
            countdown.stop();
            clearSelection();
            Theme.showError(this, new SeatAlreadyTakenException("Время брони вышло. Выберите места заново."));
        }
    }

    /** Снять выбор и отпустить места в базе. */
    private void clearSelection() {
        selected.clear();
        updateSummary();
        Background.run(() -> { bookingService.releaseAll(session); return null; }, ok -> loadSeats(),
                e -> Theme.showError(this, e));
    }

    // ===================== Заказ =====================

    private void updateSummary() {
        listModel.clear();
        for (Seat seat : selected.values()) {
            listModel.addElement("Ряд " + seat.getRow() + ", место " + seat.getNumber()
                    + "   " + Theme.money(event.calculatePrice(seat.getRow())));
        }
        if (selected.isEmpty()) {
            listModel.addElement("Выберите места на схеме");
        }
        try {
            showTotal(bookingService.prepareOrder(event, null, selected.values(), promoField.getText()));
        } catch (ValidationException e) {      // нет мест или промокод не подходит: сумма без скидки
            java.math.BigDecimal total = java.math.BigDecimal.ZERO;
            for (Seat seat : selected.values()) total = total.add(event.calculatePrice(seat.getRow()));
            totalLabel.setText(Theme.money(total));
        }
        buyButton.setEnabled(!busy && !selected.isEmpty());
        updateCountdown();
    }

    private void showTotal(Order order) {
        totalLabel.setText(Theme.money(order.getTotal()));
        totalLabel.setToolTipText(order.getDiscount().getName());
    }

    private void checkPromo() {
        try {
            showTotal(bookingService.prepareOrder(event, null, selected.values(), promoField.getText()));
        } catch (ValidationException e) {
            updateSummary();
            Theme.showError(this, e);
        }
    }

    private void buy() {
        if (busy) return;
        setBusy(true);
        List<Seat> seats = new ArrayList<>(selected.values());
        String name = nameField.getText();
        String email = emailField.getText();
        String phone = phoneField.getText();
        String promo = promoField.getText();
        Background.run(() -> bookingService.buy(event, name, email, phone, seats, promo, session), order -> {
            selected.clear();
            setBusy(false);
            updateSummary();
            showSuccess(order);
            dispose();
        }, e -> {
            setBusy(false);
            if (e instanceof SeatAlreadyTakenException) clearSelection();
            Theme.showError(this, e);
        });
    }

    private void showSuccess(Order order) {
        new TicketDialog(getOwner(), event, order).setVisible(true);
    }

    /** Закрыли окно, не купив: таймеры остановить, места отпустить. */
    @Override
    public void dispose() {
        countdown.stop();
        refresh.stop();
        bookingService.removeListener(seatListener);
        Background.run(() -> { bookingService.releaseAll(session); return null; }, ok -> {},
                e -> System.err.println("Не удалось снять бронь: " + e.getMessage()));
        super.dispose();
    }

    /** Кнопка-место. */
    private class SeatButton extends Theme.FlatButton {
        private Seat seat;

        SeatButton(Seat seat) {
            super(String.valueOf(seat.getNumber()), Theme.FREE, Color.WHITE);
            this.seat = seat;
            setFont(Theme.font(12, true));
            setBorder(new EmptyBorder(0, 0, 0, 0));
            setPreferredSize(new Dimension(32, 30));
        }

        void show(Seat fresh, boolean mine) {
            seat = fresh;
            boolean free = fresh.getStatus() == SeatStatus.FREE;
            setEnabled(free || mine);
            boolean premium = event.calculatePrice(fresh.getRow()).compareTo(event.getBasePrice()) > 0;
            setFill(mine ? Theme.SELECTED : (premium ? Theme.PREMIUM : Theme.FREE));
            setToolTipText(free || mine
                    ? "Ряд " + fresh.getRow() + ", место " + fresh.getNumber() + ": "
                      + Theme.money(event.calculatePrice(fresh.getRow()))
                      + (premium ? " (с наценкой)" : "")
                    : "Занято");
        }
    }

    /** Шапка окна зала: цвет категории + фото через PhotoCache, снизу название, дата, адрес и правило цены. */
    private class PhotoHeader extends JPanel {
        private BufferedImage photo;

        PhotoHeader() {
            super(new BorderLayout());
            setBackground(Theme.colorOf(event.getType()));
            setBorder(new EmptyBorder(16, 24, 16, 24));
            setPreferredSize(new Dimension(0, 150));

            JPanel text = new JPanel();
            text.setOpaque(false);
            text.setLayout(new BoxLayout(text, BoxLayout.Y_AXIS));
            JLabel title = Theme.label(event.getTitle(), 24, true, Color.WHITE);
            JLabel line = Theme.label(event.getDate().format(Theme.DATE) + "   " + event.getVenue()
                    + ", " + event.getVenue().getAddress(), 14, false, Color.WHITE);
            JLabel rule = Theme.label(event.getPriceRule(), 14, false, Color.WHITE);
            for (JLabel l : new JLabel[]{title, line, rule}) l.setAlignmentX(LEFT_ALIGNMENT);
            text.add(title);
            text.add(Box.createVerticalStrut(4));
            text.add(line);
            text.add(Box.createVerticalStrut(2));
            text.add(rule);
            add(text, BorderLayout.SOUTH);

            PhotoCache.load(event, image -> {
                this.photo = image;
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            PhotoCache.paintBanner(g, this, photo);
        }
    }
}
