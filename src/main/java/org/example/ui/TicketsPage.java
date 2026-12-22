package org.example.ui;

import org.example.model.PurchasedTicket;
import org.example.service.BookingService;
import org.example.thread.Background;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/** «Мои билеты»: поиск по email и возврат. */
public class TicketsPage extends Page {

    private static final String START_HINT = "Введите email, на который покупали билеты, и нажмите «Найти билеты».";
    private static final String NO_HITS = "На этот email билетов не нашлось. Проверьте адрес и попробуйте ещё раз.";

    private final BookingService bookingService;
    private final JTextField emailField = Theme.field(22);
    private final JLabel status = Theme.label(" ", 14, false, Theme.MUTED);
    private List<PurchasedTicket> tickets = List.of();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Код", "Ивент", "Площадка", "Дата", "Место", "Цена", "Статус"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }   // менять можно только через возврат
    };
    private final JTable table = new JTable(model);
    private final CardLayout cards = new CardLayout();
    private final JPanel tableSlot = new JPanel(cards);
    private final JPanel emptyBox = Theme.emptyBox(START_HINT);

    public TicketsPage(BookingService bookingService) {
        this.bookingService = bookingService;

        JPanel titleRow = new JPanel(new BorderLayout());
        titleRow.setOpaque(false);
        titleRow.add(Theme.heading("Мои билеты"), BorderLayout.WEST);
        titleRow.add(status, BorderLayout.EAST);

        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchRow.setOpaque(false);
        JButton find = Theme.primary("Найти билеты");
        find.addActionListener(e -> load());
        emailField.addActionListener(e -> load());
        searchRow.add(Theme.label("Email", 14, false, Theme.MUTED));
        searchRow.add(emailField);
        searchRow.add(find);

        JPanel top = new JPanel();
        top.setOpaque(false);
        top.setLayout(new BoxLayout(top, BoxLayout.Y_AXIS));
        titleRow.setAlignmentX(LEFT_ALIGNMENT);
        searchRow.setAlignmentX(LEFT_ALIGNMENT);
        top.add(titleRow);
        top.add(Box.createVerticalStrut(12));
        top.add(searchRow);
        add(top, BorderLayout.NORTH);

        int[] widths = {130, 190, 200, 140, 130, 90, 100};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        table.getColumnModel().getColumn(6).setCellRenderer(Theme.ticketStatusRenderer());
        tableSlot.add(Theme.scrollTable(table), "table");
        tableSlot.add(emptyBox, "empty");
        cards.show(tableSlot, "empty");
        add(tableSlot, BorderLayout.CENTER);

        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        bottom.setOpaque(false);
        JButton refund = Theme.secondary("Вернуть билет");
        refund.addActionListener(e -> refund());
        bottom.add(refund);
        add(bottom, BorderLayout.SOUTH);
    }

    @Override
    public void onOpen() {
        if (!emailField.getText().isBlank()) load();
    }

    private void load() {
        String email = emailField.getText();
        Background.run(() -> bookingService.findTickets(email), found -> {
            tickets = found;
            model.setRowCount(0);
            for (PurchasedTicket t : found) {
                model.addRow(new Object[]{t.code(), t.eventTitle(), t.venue(), t.date().format(Theme.DATE),
                        "ряд " + t.row() + ", место " + t.seat(), Theme.money(t.price()),
                        t.active() ? "Действует" : "Возвращён"});
            }
            if (found.isEmpty()) {
                status.setText("Ничего не нашлось");
                setEmpty(NO_HITS);
            } else {
                status.setText("Найдено билетов: " + found.size());
                cards.show(tableSlot, "table");
            }
        }, e -> Theme.showError(this, e));
    }

    private void setEmpty(String text) {
        tableSlot.remove(emptyBox);
        tableSlot.add(Theme.emptyBox(text), "empty");    // emptyBox — лейбл с центровкой, пересобираем под новый текст
        cards.show(tableSlot, "empty");
    }

    private void refund() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Сначала выберите билет в таблице.");
            return;
        }
        PurchasedTicket ticket = tickets.get(row);
        int answer = JOptionPane.showConfirmDialog(this,
                "Вернуть билет " + ticket.code() + "? Место снова станет свободным.",
                "Возврат билета", JOptionPane.YES_NO_OPTION);
        if (answer != JOptionPane.YES_OPTION) return;
        Background.run(() -> { bookingService.refund(ticket.id()); return null; },
                ok -> load(), e -> Theme.showError(this, e));
    }
}
