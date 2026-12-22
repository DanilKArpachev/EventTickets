package org.example.service;

import org.example.exception.SeatAlreadyTakenException;
import org.example.exception.ValidationException;
import org.example.model.Customer;
import org.example.model.Event;
import org.example.model.Order;
import org.example.model.PurchasedTicket;
import org.example.model.Seat;
import org.example.model.discount.PromoCodes;
import org.example.repository.OrderRepository;
import org.example.repository.SeatRepository;

import java.sql.SQLException;
import java.util.Collection;
import java.util.List;

/** Бронь мест, покупка и возврат. О любом изменении мест сообщает подписчикам (Observer). */
public class BookingService extends ObservableService {

    public static final int HOLD_SECONDS = 5 * 60;
    public static final int MAX_SEATS = 6;

    private final SeatRepository seats;
    private final OrderRepository orders;

    public BookingService(SeatRepository seats, OrderRepository orders) {
        this.seats = seats;
        this.orders = orders;
    }

    public List<Seat> getSeats(Event event) throws SQLException {
        return seats.findByEvent(event.getId());
    }

    /** Возвращает, сколько секунд осталось до конца брони. */
    public int hold(Seat seat, String session) throws SQLException, SeatAlreadyTakenException {
        int left = seats.hold(seat.getId(), session, HOLD_SECONDS)
                .orElseThrow(() -> new SeatAlreadyTakenException("Это место только что заняли: " + seat + "."));
        notifyListeners();
        return left;
    }

    public void release(Seat seat, String session) throws SQLException {
        seats.release(seat.getId(), session);
        notifyListeners();
    }

    public void releaseAll(String session) throws SQLException {
        seats.releaseAll(session);
        notifyListeners();
    }

    /** Вызывается фоновым потоком HoldExpiryTask. */
    public void releaseExpired() throws SQLException {
        if (seats.releaseExpired() > 0) {
            notifyListeners();
        }
    }

    /** Собрать заказ и посчитать сумму, ничего не сохраняя. */
    public Order prepareOrder(Event event, Customer customer, Collection<Seat> selected, String promoCode)
            throws ValidationException {
        if (selected.isEmpty()) {
            throw new ValidationException("Выберите хотя бы одно место.");
        }
        if (selected.size() > MAX_SEATS) {
            throw new ValidationException("За один раз можно купить не больше " + MAX_SEATS + " билетов.");
        }
        return new Order(event, customer, selected, PromoCodes.find(promoCode, selected.size()));
    }

    public Order buy(Event event, String name, String email, String phone,
                     Collection<Seat> selected, String promoCode, String session)
            throws ValidationException, SQLException {
        if (event.isStarted()) {
            throw new ValidationException("Ивент уже начался, продажа закрыта.");
        }
        if (name.isBlank()) {
            throw new ValidationException("Введите имя.");
        }
        String cleanEmail = normalizeEmail(email);
        String cleanPhone = phone.replaceAll("[\\s()-]", "");
        if (!cleanPhone.matches("\\+?\\d{10,15}")) {
            throw new ValidationException("Телефон введён неверно. Пример: +7 701 123 45 67");
        }
        Customer customer = new Customer(0, name.trim(), cleanEmail, cleanPhone);
        Order order = prepareOrder(event, customer, selected, promoCode);
        orders.save(order, session);
        notifyListeners();
        return order;
    }

    public List<PurchasedTicket> findTickets(String email) throws ValidationException, SQLException {
        return orders.findTicketsByEmail(normalizeEmail(email));
    }

    public void refund(int ticketId) throws ValidationException, SQLException {
        if (!orders.refund(ticketId)) {
            throw new ValidationException("Билет уже возвращён или ивент начался.");
        }
        notifyListeners();
    }

    private String normalizeEmail(String email) throws ValidationException {
        String clean = email == null ? "" : email.trim().toLowerCase();
        if (!clean.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
            throw new ValidationException("Email введён неверно. Пример: name@mail.kz");
        }
        return clean;
    }
}
