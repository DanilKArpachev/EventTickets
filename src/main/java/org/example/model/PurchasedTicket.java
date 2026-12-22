package org.example.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Строка страницы «Мои билеты»: данные из нескольких таблиц (JOIN). */
public record PurchasedTicket(int id, String code, String eventTitle, String venue, LocalDateTime date,
                              int row, int seat, BigDecimal price, boolean active) {}
