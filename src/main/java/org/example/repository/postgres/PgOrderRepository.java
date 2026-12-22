package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.exception.SeatAlreadyTakenException;
import org.example.model.Order;
import org.example.model.PurchasedTicket;
import org.example.model.Ticket;
import org.example.repository.OrderRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PgOrderRepository implements OrderRepository {

    @Override
    public void save(Order order, String session) throws SQLException, SeatAlreadyTakenException {
        try (Connection c = DBConnection.getInstance().connect()) {
            c.setAutoCommit(false);      // начало транзакции: сохранится либо всё, либо ничего
            try {
                sellSeats(c, order, session);
                int orderId = insertOrder(c, order, saveCustomer(c, order));
                insertTickets(c, order, orderId);
                c.commit();
            } catch (SQLException | SeatAlreadyTakenException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    /** Продать можно только место, которое ещё забронировано за этой сессией. */
    private void sellSeats(Connection c, Order order, String session)
            throws SQLException, SeatAlreadyTakenException {
        String sql = "UPDATE seats SET status = 'SOLD', held_by = NULL, held_until = NULL "
                + "WHERE id = ? AND event_id = ? AND status = 'HELD' AND held_by = ? AND held_until > now()";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Ticket ticket : order.getTickets()) {
                ps.setInt(1, ticket.getSeat().getId());
                ps.setInt(2, order.getEvent().getId());
                ps.setString(3, session);
                if (ps.executeUpdate() != 1) {
                    throw new SeatAlreadyTakenException("Время брони вышло (" + ticket.getSeat()
                            + "). Выберите места заново.");
                }
            }
        }
    }

    /** Покупатель определяется по email: если он уже есть, обновляем имя и телефон. */
    private int saveCustomer(Connection c, Order order) throws SQLException {
        String sql = "INSERT INTO customers (name, email, phone) VALUES (?, ?, ?) "
                + "ON CONFLICT (email) DO UPDATE SET name = EXCLUDED.name, phone = EXCLUDED.phone RETURNING id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, order.getCustomer().getName());
            ps.setString(2, order.getCustomer().getEmail());
            ps.setString(3, order.getCustomer().getPhone());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private int insertOrder(Connection c, Order order, int customerId) throws SQLException {
        String sql = "INSERT INTO orders (customer_id, discount, total) VALUES (?, ?, ?) RETURNING id";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, customerId);
            ps.setString(2, order.getDiscount().getName());
            ps.setBigDecimal(3, order.getTotal());
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private void insertTickets(Connection c, Order order, int orderId) throws SQLException {
        String sql = "INSERT INTO tickets (order_id, seat_id, code, price) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (Ticket ticket : order.getTickets()) {
                ps.setInt(1, orderId);
                ps.setInt(2, ticket.getSeat().getId());
                ps.setString(3, ticket.getCode());
                ps.setBigDecimal(4, ticket.getPrice());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    @Override
    public List<PurchasedTicket> findTicketsByEmail(String email) throws SQLException {
        String sql = "SELECT t.id, t.code, e.title, v.name || ', ' || v.city AS venue, e.event_date, "
                + "s.row_num, s.seat_num, t.price, t.status "
                + "FROM tickets t JOIN orders o ON o.id = t.order_id "
                + "JOIN customers cu ON cu.id = o.customer_id "
                + "JOIN seats s ON s.id = t.seat_id "
                + "JOIN events e ON e.id = s.event_id JOIN venues v ON v.id = e.venue_id "
                + "WHERE cu.email = ? ORDER BY t.id DESC";
        List<PurchasedTicket> list = new ArrayList<>();
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, email);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new PurchasedTicket(rs.getInt("id"), rs.getString("code"), rs.getString("title"),
                            rs.getString("venue"), rs.getTimestamp("event_date").toLocalDateTime(),
                            rs.getInt("row_num"), rs.getInt("seat_num"), rs.getBigDecimal("price"),
                            "ACTIVE".equals(rs.getString("status"))));
                }
            }
        }
        return list;
    }

    @Override
    public boolean refund(int ticketId) throws SQLException {
        String refund = "UPDATE tickets t SET status = 'REFUNDED' FROM seats s JOIN events e ON e.id = s.event_id "
                + "WHERE t.id = ? AND s.id = t.seat_id AND t.status = 'ACTIVE' "
                + "AND e.event_date > LOCALTIMESTAMP RETURNING t.seat_id";
        try (Connection c = DBConnection.getInstance().connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement ps = c.prepareStatement(refund);
                 PreparedStatement free = c.prepareStatement("UPDATE seats SET status = 'FREE' WHERE id = ?")) {
                ps.setInt(1, ticketId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (!rs.next()) {
                        c.rollback();
                        return false;
                    }
                    free.setInt(1, rs.getInt(1));
                }
                free.executeUpdate();
                c.commit();
                return true;
            } catch (SQLException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
