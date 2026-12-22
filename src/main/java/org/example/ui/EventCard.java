package org.example.ui;

import org.example.model.Event;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Карточка ивента в афише. Подсвечивается при наведении. */
public class EventCard extends JPanel {

    private static final LineBorder IDLE = new LineBorder(Theme.BORDER);
    private static final LineBorder HOVER = new LineBorder(Theme.INK);

    public EventCard(Event event, Runnable onBuy) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(IDLE);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));

        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBorder(new EmptyBorder(14, 16, 8, 16));
        info.add(Theme.label(event.getDate().format(Theme.DATE), 15, true, Theme.INK));
        info.add(Box.createVerticalStrut(4));
        info.add(Theme.label(event.getVenue().toString(), 14, false, Theme.MUTED));
        info.add(Box.createVerticalStrut(10));
        info.add(new WrapText(event.getDescription(), 2));

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.setBorder(new EmptyBorder(6, 16, 16, 16));
        bottom.add(Theme.label("от " + Theme.money(event.getMinPrice()), 16, true, Theme.INK), BorderLayout.WEST);
        JButton buy = Theme.primary("Выбрать места");
        buy.addActionListener(e -> onBuy.run());
        bottom.add(buy, BorderLayout.EAST);

        add(new EventBanner(event), BorderLayout.NORTH);
        add(info, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);

        addHover(this);   // слушаем hover и у вложенных элементов — иначе рамка «мигает» над детьми
    }

    private void addHover(Component c) {
        MouseAdapter hover = new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) { setBorder(HOVER); }
            @Override public void mouseExited(MouseEvent e) {
                try {
                    // Проверяем, что мышь действительно ушла с карточки, а не на дочерний компонент
                    Point screen = e.getLocationOnScreen();
                    Rectangle bounds = new Rectangle(getLocationOnScreen(), getSize());
                    if (!bounds.contains(screen)) setBorder(IDLE);
                } catch (IllegalComponentStateException ignored) {
                    setBorder(IDLE);
                }
            }
        };
        c.addMouseListener(hover);
        if (c instanceof Container cn) {
            for (Component child : cn.getComponents()) addHover(child);
        }
    }

    /** Текст с переносом строк. */
    private static class WrapText extends JTextArea {
        WrapText(String text, int rows) {
            super(text, rows, 10);
            setFont(Theme.font(14, false));
            setForeground(Theme.INK);
            setLineWrap(true);
            setWrapStyleWord(true);
            setEditable(false);
            setFocusable(false);
            setOpaque(false);
            setBorder(null);
            setAlignmentX(LEFT_ALIGNMENT);
        }
    }
}
