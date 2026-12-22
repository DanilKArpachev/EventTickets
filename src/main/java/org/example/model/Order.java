package org.example.model;

import org.example.model.discount.DiscountStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.List;

/** Заказ. КОМПОЗИЦИЯ: заказ сам создаёт свои билеты, без заказа они не существуют. */
public class Order {

    private final Event event;
    private final Customer customer;
    private final DiscountStrategy discount;
    private final List<Ticket> tickets = new ArrayList<>();

    public Order(Event event, Customer customer, Collection<Seat> seats, DiscountStrategy discount) {
        this.event = event;
        this.customer = customer;
        this.discount = discount;
        for (Seat seat : seats) {
            BigDecimal price = discount.apply(event.calculatePrice(seat.getRow()))
                    .setScale(0, RoundingMode.HALF_UP);
            tickets.add(new Ticket(seat, price));
        }
    }

    public BigDecimal getTotal() {
        BigDecimal total = BigDecimal.ZERO;
        for (Ticket ticket : tickets) {
            total = total.add(ticket.getPrice());
        }
        return total;
    }

    public Event getEvent() { return event; }
    public Customer getCustomer() { return customer; }
    public DiscountStrategy getDiscount() { return discount; }
    public List<Ticket> getTickets() { return Collections.unmodifiableList(tickets); }
}
