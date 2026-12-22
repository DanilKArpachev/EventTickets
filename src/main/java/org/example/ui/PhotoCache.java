package org.example.ui;

import org.example.model.Event;

import javax.imageio.ImageIO;
import javax.swing.SwingWorker;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.function.Consumer;

/**
 * Общий кэш и асинхронная загрузка фото ивентов.
 * Сначала ищется личное фото (id.jpg), потом общее для категории (concert.jpg, standup.jpg, festival.jpg).
 * Фото читается в фоне (SwingWorker), загруженные снимки хранятся в Map и второй раз с диска не читаются.
 */
public final class PhotoCache {

    private static final int MAX_WIDTH = 1000;
    // Имя файла → фото. Optional.empty() = файла нет, второй раз не ищем
    private static final Map<String, Optional<BufferedImage>> CACHE = new ConcurrentHashMap<>();

    private PhotoCache() {}

    /** Асинхронно загружает фото ивента и вызывает onReady в потоке интерфейса (null — если фото нет). */
    public static void load(Event event, Consumer<BufferedImage> onReady) {
        String own = event.getId() + ".jpg";
        String common = event.getType().name().toLowerCase() + ".jpg";
        Optional<BufferedImage> ready = CACHE.get(own);
        if (ready != null && ready.isEmpty()) ready = CACHE.get(common);
        if (ready != null) {
            onReady.accept(ready.orElse(null));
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
                    onReady.accept(get().orElse(null));
                } catch (InterruptedException | ExecutionException e) {
                    System.err.println("Не удалось загрузить фото: " + e.getMessage());
                    onReady.accept(null);
                }
            }
        }.execute();
    }

    /**
     * Рисует фото «обложкой» компонента: заполняет его целиком без искажений
     * и накладывает тёмный градиент снизу, чтобы белый текст всегда читался.
     */
    public static void paintBanner(Graphics g, Component c, BufferedImage photo) {
        if (photo == null) return;
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double scale = Math.max((double) c.getWidth() / photo.getWidth(),
                                (double) c.getHeight() / photo.getHeight());
        int w = (int) Math.ceil(photo.getWidth() * scale);
        int h = (int) Math.ceil(photo.getHeight() * scale);
        g2.drawImage(photo, (c.getWidth() - w) / 2, (c.getHeight() - h) / 2, w, h, null);
        g2.setPaint(new GradientPaint(0, c.getHeight() * 0.25f, new Color(0, 0, 0, 0),
                0, c.getHeight(), new Color(0, 0, 0, 215)));
        g2.fillRect(0, 0, c.getWidth(), c.getHeight());
        g2.dispose();
    }

    private static Optional<BufferedImage> find(String file) {
        return CACHE.computeIfAbsent(file, PhotoCache::read);
    }

    private static Optional<BufferedImage> read(String file) {
        try (InputStream in = PhotoCache.class.getResourceAsStream("/images/" + file)) {
            BufferedImage image = in == null ? null : ImageIO.read(in);
            return Optional.ofNullable(image).map(PhotoCache::shrink);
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
}
