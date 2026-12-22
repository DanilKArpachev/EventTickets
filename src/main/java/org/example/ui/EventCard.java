package org.example.ui;

import org.example.model.Event;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import java.awt.*;

/** Карточка ивента в афише. */
public class EventCard extends JPanel {

    public EventCard(Event event, Runnable onBuy) {
        super(new BorderLayout());
        setBackground(Theme.SURFACE);
        setBorder(new LineBorder(Theme.BORDER));

        JPanel banner = new JPanel(new BorderLayout());
        banner.setBackground(Theme.colorOf(event.getType()));
        banner.setBorder(new EmptyBorder(14, 16, 14, 16));
        banner.add(Theme.label(event.getType().toString(), 13, false, Color.WHITE), BorderLayout.NORTH);
        banner.add(Theme.label(event.getTitle(), 20, true, Color.WHITE), BorderLayout.CENTER);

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

        add(banner, BorderLayout.NORTH);
        add(info, BorderLayout.CENTER);
        add(bottom, BorderLayout.SOUTH);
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
