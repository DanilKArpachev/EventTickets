package org.example.model.discount;

import org.example.exception.ValidationException;

import java.util.Map;

/** Промокод → стратегия скидки. */
public final class PromoCodes {

    private static final Map<String, DiscountStrategy> CODES = Map.of(
            "STUDENT", new StudentDiscount(),
            "GROUP", new GroupDiscount());

    private PromoCodes() {}

    public static DiscountStrategy find(String code, int ticketCount) throws ValidationException {
        if (code == null || code.isBlank()) return new NoDiscount();
        DiscountStrategy strategy = CODES.get(code.trim().toUpperCase());
        if (strategy == null) {
            throw new ValidationException("Промокод «" + code.trim() + "» не найден.");
        }
        if (ticketCount < strategy.getMinTickets()) {
            throw new ValidationException("Этот промокод действует от " + strategy.getMinTickets() + " билетов.");
        }
        return strategy;
    }
}
