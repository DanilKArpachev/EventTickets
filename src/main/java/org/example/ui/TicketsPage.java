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

    private final BookingService bookingService;
    private final JTextField emailField = Theme.field(22);
    private final JLabel status = Theme.label("Введите email, на который покупали билеты", 14, false, Theme.MUTED);
    private List<PurchasedTicket> tickets = List.of();

    private final DefaultTableModel model = new DefaultTableModel(
            new String[]{"Код", "Ивент", "Площадка", "Дата", "Место", "Цена", "Статус"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }   // менять можно только через возврат
    };
    private final JTable table = new JTable(model);

    public TicketsPage(BookingService bookingService) {
        this.bookingService = bookingService;

        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        top.setOpaque(false);
        JButton find = Theme.primary("Найти билеты");
        find.addActionListener(e -> load());
        emailField.addActionListener(e -> load());
        top.add(Theme.label("Email", 14, false, Theme.MUTED));
        top.add(emailField);
        top.add(find);
        top.add(status);
        add(top, BorderLayout.NORTH);

        table.setFont(Theme.font(14, false));
        table.setRowHeight(34);
        table.getTableHeader().setFont(Theme.font(13, true));
        table.setGridColor(Theme.BORDER);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        int[] widths = {130, 190, 200, 140, 130, 90, 100};
        for (int i = 0; i < widths.length; i++) table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(Theme.BORDER));
        add(scroll, BorderLayout.CENTER);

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
            status.setText(found.isEmpty() ? "На этот email билетов нет" : "Найдено билетов: " + found.size());
        }, e -> Theme.showError(this, e));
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
