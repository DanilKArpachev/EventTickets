package org.example.ui;

import org.example.model.Event;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;

/**
 * Шапка карточки с фото. Фото ищется в src/main/resources/images:
 * сначала личное (3.jpg — по ID ивента), потом общее для категории (concert.jpg, standup.jpg, festival.jpg).
 * Если ничего нет, остаётся цвет категории.
 */
public class EventBanner extends JPanel {

    private static final int HEIGHT = 170;
    private static final int MAX_WIDTH = 1000;   // большие фото уменьшаем, чтобы не занимать память

    // Кэш: имя файла → фото. Optional.empty() = файла нет, второй раз не ищем
    private static final Map<String, Optional<BufferedImage>> CACHE = new ConcurrentHashMap<>();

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

        loadPhoto(event.getId() + ".jpg", event.getType().name().toLowerCase() + ".jpg");
    }

    /** Чтение файла идёт в фоне (SwingWorker), чтобы афиша открывалась сразу. */
    private void loadPhoto(String own, String common) {
        Optional<BufferedImage> ready = CACHE.get(own);
        if (ready != null && ready.isEmpty()) ready = CACHE.get(common);
        if (ready != null) {
            photo = ready.orElse(null);
            return;
        }
        new SwingWorker<Optional<BufferedImage>, Void>() {
            @Override
            protected Optional<BufferedImage> doInBackground() {
                return find(own).or(() -> find(common));
            }

            @Override
            protected void done() {
                try {
                    photo = get().orElse(null);
                    repaint();
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Не удалось загрузить фото: " + e.getMessage());
                }
            }
        }.execute();
    }

    private static Optional<BufferedImage> find(String file) {
        return CACHE.computeIfAbsent(file, EventBanner::read);
    }

    private static Optional<BufferedImage> read(String file) {
        try (InputStream in = EventBanner.class.getResourceAsStream("/images/" + file)) {
            BufferedImage image = in == null ? null : ImageIO.read(in);
            return Optional.ofNullable(image).map(EventBanner::shrink);
        } catch (IOException e) {
            System.err.println("Фото " + file + " повреждено: " + e.getMessage());
            return Optional.empty();
        }
    }

    /** Уменьшает фото в несколько шагов по 2 раза — так картинка остаётся чёткой. */
    private static BufferedImage shrink(BufferedImage source) {
        BufferedImage image = source;
        while (image.getWidth() > MAX_WIDTH) {
            int width = Math.max(MAX_WIDTH, image.getWidth() / 2);
            int height = Math.max(1, image.getHeight() * width / image.getWidth());
            BufferedImage smaller = new BufferedImage(width, height, BufferedImage.TYPE_INT_RGB);
            Graphics2D g = smaller.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(image, 0, 0, width, height, null);
            g.dispose();
            image = smaller;
        }
        return image;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        if (photo == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        // Заполняем шапку целиком без искажений, лишнее обрезается по краям
        double scale = Math.max((double) getWidth() / photo.getWidth(), (double) getHeight() / photo.getHeight());
        int w = (int) Math.ceil(photo.getWidth() * scale);
        int h = (int) Math.ceil(photo.getHeight() * scale);
        g2.drawImage(photo, (getWidth() - w) / 2, (getHeight() - h) / 2, w, h, null);
        // Затемнение снизу, чтобы белый текст читался на любом фото
        g2.setPaint(new GradientPaint(0, getHeight() * 0.25f, new Color(0, 0, 0, 0),
                0, getHeight(), new Color(0, 0, 0, 215)));
        g2.fillRect(0, 0, getWidth(), getHeight());
        g2.dispose();
    }
}
