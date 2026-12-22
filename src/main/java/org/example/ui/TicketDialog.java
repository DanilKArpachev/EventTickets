package org.example.ui;

import org.example.model.Event;
import org.example.model.Order;
import org.example.model.Ticket;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.List;

/**
 * Окно купленного билета: баннер с фото, крупный код, пунктирная линия отрыва, цена.
 * Если билетов несколько — пролистываются кнопками «Предыдущий / Следующий».
 */
public class TicketDialog extends JDialog {

    private final Event event;
    private final List<Ticket> tickets;
    private BufferedImage photo;
    private int index;

    private final JLabel pageLabel = Theme.label(" ", 12, false, Theme.MUTED);
    private final JLabel seatLabel = Theme.label(" ", 20, true, Theme.INK);
    private final JLabel codeLabel = Theme.label(" ", 28, true, Theme.INK);
    private final JLabel priceLabel = Theme.label(" ", 18, true, Theme.INK);
    private final JButton prev = Theme.secondary("← Предыдущий");
    private final JButton next = Theme.secondary("Следующий →");

    public TicketDialog(Window owner, Event event, Order order) {
        super(owner, "Билет", ModalityType.APPLICATION_MODAL);
        this.event = event;
        this.tickets = order.getTickets();
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Theme.SURFACE);
        root.add(new TicketBanner(), BorderLayout.NORTH);
        root.add(createBody(), BorderLayout.CENTER);
        root.add(createBottom(), BorderLayout.SOUTH);
        setContentPane(root);

        setSize(480, 600);
        setLocationRelativeTo(owner);
        show(0);
    }

    private JComponent createBody() {
        JPanel body = new JPanel();
        body.setBackground(Theme.SURFACE);
        body.setLayout(new BoxLayout(body, BoxLayout.Y_AXIS));
        body.setBorder(new EmptyBorder(20, 28, 8, 28));
        leftAlign(pageLabel, seatLabel, codeLabel, priceLabel);

        body.add(pageLabel);
        body.add(Box.createVerticalStrut(4));
        body.add(seatLabel);
        body.add(Box.createVerticalStrut(16));
        DashedLine line = new DashedLine();
        line.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(line);
        body.add(Box.createVerticalStrut(16));
        JLabel codeCaption = Theme.label("Код билета", 12, false, Theme.MUTED);
        codeCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(codeCaption);
        body.add(Box.createVerticalStrut(4));
        body.add(codeLabel);
        body.add(Box.createVerticalStrut(16));
        JLabel priceCaption = Theme.label("Цена", 12, false, Theme.MUTED);
        priceCaption.setAlignmentX(Component.LEFT_ALIGNMENT);
        body.add(priceCaption);
        body.add(Box.createVerticalStrut(4));
        body.add(priceLabel);
        body.add(Box.createVerticalGlue());
        return body;
    }

    private JComponent createBottom() {
        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(Theme.SURFACE);
        bottom.setBorder(new EmptyBorder(8, 24, 20, 24));

        JPanel nav = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        nav.setOpaque(false);
        prev.addActionListener(e -> show(index - 1));
        next.addActionListener(e -> show(index + 1));
        nav.add(prev);
        nav.add(next);
        bottom.add(nav, BorderLayout.WEST);

        JButton close = Theme.primary("Готово");
        close.addActionListener(e -> dispose());
        bottom.add(close, BorderLayout.EAST);
        return bottom;
    }

    private void show(int i) {
        if (i < 0 || i >= tickets.size()) return;
        index = i;
        Ticket t = tickets.get(i);
        pageLabel.setText(tickets.size() == 1
                ? "БИЛЕТ"
                : "БИЛЕТ " + (i + 1) + " ИЗ " + tickets.size());
        seatLabel.setText("Ряд " + t.getSeat().getRow() + ", место " + t.getSeat().getNumber());
        codeLabel.setText(t.getCode());
        priceLabel.setText(Theme.money(t.getPrice()));
        boolean many = tickets.size() > 1;
        prev.setVisible(many);
        next.setVisible(many);
        prev.setEnabled(i > 0);
        next.setEnabled(i < tickets.size() - 1);
    }

    private static void leftAlign(JComponent... components) {
        for (JComponent c : components) c.setAlignmentX(Component.LEFT_ALIGNMENT);
    }

    /** Фото ивента + название и дата поверх; тёмный градиент под белым текстом. */
    private class TicketBanner extends JPanel {
        TicketBanner() {
            super(new BorderLayout());
            setBackground(Theme.colorOf(event.getType()));
            setBorder(new EmptyBorder(14, 24, 14, 24));
            setPreferredSize(new Dimension(0, 150));
            JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
            text.setOpaque(false);
            text.add(Theme.label(event.getTitle(), 22, true, Color.WHITE));
            text.add(Theme.label(event.getDate().format(Theme.DATE) + "   " + event.getVenue(),
                    13, false, Color.WHITE));
            add(text, BorderLayout.SOUTH);
            PhotoCache.load(event, image -> {
                photo = image;
                repaint();
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            PhotoCache.paintBanner(g, this, photo);
        }
    }

    /** Пунктирная линия отрыва — как на бумажных билетах. */
    private static class DashedLine extends JPanel {
        DashedLine() {
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 2));
            setPreferredSize(new Dimension(0, 2));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setColor(Theme.BORDER);
            g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 0f,
                    new float[]{6f, 6f}, 0f));
            int y = getHeight() / 2;
            g2.drawLine(0, y, getWidth(), y);
            g2.dispose();
        }
    }
}
