package org.example.repository;

import org.example.exception.SeatAlreadyTakenException;
import org.example.model.Order;
import org.example.model.PurchasedTicket;

import java.sql.SQLException;
import java.util.List;

public interface OrderRepository {

    /** Сохраняет заказ, билеты и помечает места проданными — всё в одной транзакции. */
    void save(Order order, String session) throws SQLException, SeatAlreadyTakenException;

    List<PurchasedTicket> findTicketsByEmail(String email) throws SQLException;

    /** Возврат билета. false — билет уже возвращён или ивент начался. */
    boolean refund(int ticketId) throws SQLException;
}
