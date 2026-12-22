package org.example.model;

import java.math.BigDecimal;
import java.security.SecureRandom;

/** Билет. Конструктор доступен только внутри пакета: билет создаёт заказ (композиция). */
public class Ticket {

    private static final String ALPHABET = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
    private static final SecureRandom RANDOM = new SecureRandom();

    private final Seat seat;
    private final BigDecimal price;
    private final String code;

    Ticket(Seat seat, BigDecimal price) {
        this.seat = seat;
        this.price = price;
        this.code = generateCode();
    }

    private static String generateCode() {
        StringBuilder sb = new StringBuilder("TKT-");
        for (int i = 0; i < 8; i++) {
            sb.append(ALPHABET.charAt(RANDOM.nextInt(ALPHABET.length())));
        }
        return sb.toString();
    }

    public Seat getSeat() { return seat; }
    public BigDecimal getPrice() { return price; }
    public String getCode() { return code; }
}
