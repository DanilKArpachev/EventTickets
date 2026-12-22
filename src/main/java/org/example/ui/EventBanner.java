package org.example.ui;

import org.example.model.Event;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Шапка карточки ивента: цвет категории + фото через PhotoCache, снизу название и тип. */
public class EventBanner extends JPanel {

    private static final int HEIGHT = 170;

    private BufferedImage photo;

    public EventBanner(Event event) {
        super(new BorderLayout());
        setBackground(Theme.colorOf(event.getType()));
        setBorder(new EmptyBorder(14, 16, 14, 16));
        setPreferredSize(new Dimension(0, HEIGHT));

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        text.add(Theme.label(event.getType().toString(), 13, false, Color.WHITE));
        text.add(Theme.label(event.getTitle(), 20, true, Color.WHITE));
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
