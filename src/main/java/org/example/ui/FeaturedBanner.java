package org.example.ui;

import org.example.model.Event;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;

/** Широкий баннер ближайшего ивента на афише: фото, название, дата, «от …», кнопка. */
public class FeaturedBanner extends JPanel {

    private static final int HEIGHT = 220;

    private final Event event;
    private BufferedImage photo;

    public FeaturedBanner(Event event, Runnable onBuy) {
        super(new BorderLayout());
        this.event = event;
        setBackground(Theme.colorOf(event.getType()));
        setBorder(new EmptyBorder(22, 28, 22, 28));
        setPreferredSize(new Dimension(0, HEIGHT));
        setMaximumSize(new Dimension(Integer.MAX_VALUE, HEIGHT));

        JPanel left = new JPanel();
        left.setOpaque(false);
        left.setLayout(new BoxLayout(left, BoxLayout.Y_AXIS));
        JLabel caption = Theme.label("БЛИЖАЙШИЙ ИВЕНТ", 12, true, Color.WHITE);
        JLabel title = Theme.label(event.getTitle(), 28, true, Color.WHITE);
        JLabel line = Theme.label(event.getDate().format(Theme.DATE) + "   " + event.getVenue(),
                14, false, Color.WHITE);
        JLabel price = Theme.label("от " + Theme.money(event.getMinPrice()), 16, true, Color.WHITE);
        for (JLabel l : new JLabel[]{caption, title, line, price}) l.setAlignmentX(LEFT_ALIGNMENT);
        left.add(caption);
        left.add(Box.createVerticalStrut(6));
        left.add(title);
        left.add(Box.createVerticalStrut(6));
        left.add(line);
        left.add(Box.createVerticalStrut(6));
        left.add(price);

        JButton buy = Theme.primary("Выбрать места");
        buy.addActionListener(e -> onBuy.run());
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        right.setOpaque(false);
        right.add(buy);

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setOpaque(false);
        bottom.add(left, BorderLayout.WEST);
        bottom.add(right, BorderLayout.EAST);
        add(bottom, BorderLayout.SOUTH);

        PhotoCache.load(event, image -> {
            this.photo = image;
            repaint();
        });
    }

    public Event getEvent() { return event; }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        PhotoCache.paintBanner(g, this, photo);
    }
}
