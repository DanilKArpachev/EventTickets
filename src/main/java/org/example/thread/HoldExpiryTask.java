package org.example.thread;

import org.example.service.BookingService;

import java.sql.SQLException;

/**
 * МНОГОПОТОЧНОСТЬ: отдельный поток каждые 5 секунд снимает просроченные брони.
 * Работает, пока открыта программа; останавливается методом stop().
 */
public class HoldExpiryTask implements Runnable {

    private static final long INTERVAL_MS = 5_000;

    private final BookingService bookingService;
    private volatile boolean running = true;   // volatile: другой поток сразу увидит изменение
    private Thread thread;

    public HoldExpiryTask(BookingService bookingService) {
        this.bookingService = bookingService;
    }

    public void start() {
        thread = new Thread(this, "hold-expiry");
        thread.setDaemon(true);
        thread.start();
    }

    public void stop() {
        running = false;
        if (thread != null) thread.interrupt();
    }

    @Override
    public void run() {
        while (running) {
            try {
                bookingService.releaseExpired();
            } catch (SQLException e) {
                System.err.println("Не удалось снять просроченные брони: " + e.getMessage());
            }
            try {
                Thread.sleep(INTERVAL_MS);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return;
            }
        }
    }
}
