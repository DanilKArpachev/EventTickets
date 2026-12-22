package org.example;

import org.example.exception.SeatAlreadyTakenException;
import org.example.model.Event;
import org.example.model.Seat;
import org.example.model.SeatStatus;
import org.example.repository.RepositoryFactory;
import org.example.service.BookingService;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Проверка многопоточности: 20 «покупателей» одновременно бронируют одно и то же место.
 * Правильный результат: место получает ровно один. После проверки место снова свободно.
 */
public class RaceCheck {

    private static final int BUYERS = 20;

    public static void main(String[] args) throws Exception {
        BookingService booking = new BookingService(RepositoryFactory.seats(), RepositoryFactory.orders());
        Event event = RepositoryFactory.events().findAll().get(0);
        Seat seat = findFree(booking, event);
        System.out.println("Ивент: " + event.getTitle() + ", " + seat);

        AtomicInteger success = new AtomicInteger();
        AtomicInteger refused = new AtomicInteger();
        CountDownLatch start = new CountDownLatch(1);   // чтобы все потоки стартовали вместе
        List<Thread> threads = new ArrayList<>();
        for (int i = 1; i <= BUYERS; i++) {
            String session = "race-check-" + i;
            Thread thread = new Thread(() -> {
                try {
                    start.await();
                    booking.hold(seat, session);
                    success.incrementAndGet();
                } catch (SeatAlreadyTakenException e) {
                    refused.incrementAndGet();
                } catch (Exception e) {
                    System.err.println("Ошибка потока: " + e.getMessage());
                }
            });
            threads.add(thread);
            thread.start();
        }
        start.countDown();
        for (Thread thread : threads) thread.join();

        for (int i = 1; i <= BUYERS; i++) booking.releaseAll("race-check-" + i);

        System.out.println("Покупателей: " + BUYERS);
        System.out.println("Забронировали: " + success.get());
        System.out.println("Получили отказ: " + refused.get());
        System.out.println(success.get() == 1 && refused.get() == BUYERS - 1 ? "ТЕСТ ПРОЙДЕН" : "ТЕСТ НЕ ПРОЙДЕН");
    }

    private static Seat findFree(BookingService booking, Event event) throws Exception {
        for (Seat seat : booking.getSeats(event)) {
            if (seat.getStatus() == SeatStatus.FREE) return seat;
        }
        throw new IllegalStateException("На ивенте «" + event.getTitle() + "» нет свободных мест.");
    }
}
