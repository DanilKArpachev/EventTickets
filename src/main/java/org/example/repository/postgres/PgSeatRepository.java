package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Seat;
import org.example.model.SeatStatus;
import org.example.repository.SeatRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;

public class PgSeatRepository implements SeatRepository {

    @Override
    public List<Seat> findByEvent(int eventId) throws SQLException {
        String sql = "SELECT id, row_num, seat_num, status FROM seats WHERE event_id = ? ORDER BY row_num, seat_num";
        List<Seat> list = new ArrayList<>();
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, eventId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new Seat(rs.getInt("id"), rs.getInt("row_num"), rs.getInt("seat_num"),
                            SeatStatus.valueOf(rs.getString("status"))));
                }
            }
        }
        return list;
    }

    /**
     * Проверка «свободно?» и бронь — ОДИН запрос UPDATE, поэтому два покупателя
     * не могут занять одно место одновременно: у второго обновится 0 строк.
     * Срок у всех мест сессии общий: он идёт от первого выбранного места.
     */
    @Override
    public OptionalInt hold(int seatId, String session, int holdSeconds) throws SQLException {
        String sql = "UPDATE seats SET status = 'HELD', held_by = ?, held_until = COALESCE("
                + "  (SELECT MIN(held_until) FROM seats WHERE held_by = ? AND status = 'HELD' AND held_until > now()), "
                + "  now() + make_interval(secs => ?)) "
                + "WHERE id = ? AND (status = 'FREE' OR (status = 'HELD' AND held_until <= now())) "
                + "RETURNING CEIL(EXTRACT(EPOCH FROM held_until - now()))::int";
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, session);
            ps.setString(2, session);
            ps.setDouble(3, holdSeconds);
            ps.setInt(4, seatId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? OptionalInt.of(rs.getInt(1)) : OptionalInt.empty();
            }
        }
    }

    @Override
    public void release(int seatId, String session) throws SQLException {
        String sql = "UPDATE seats SET status = 'FREE', held_by = NULL, held_until = NULL "
                + "WHERE id = ? AND held_by = ? AND status = 'HELD'";
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, seatId);
            ps.setString(2, session);
            ps.executeUpdate();
        }
    }

    @Override
    public void releaseAll(String session) throws SQLException {
        String sql = "UPDATE seats SET status = 'FREE', held_by = NULL, held_until = NULL "
                + "WHERE held_by = ? AND status = 'HELD'";
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, session);
            ps.executeUpdate();
        }
    }

    @Override
    public int releaseExpired() throws SQLException {
        String sql = "UPDATE seats SET status = 'FREE', held_by = NULL, held_until = NULL "
                + "WHERE status = 'HELD' AND held_until <= now()";
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            return ps.executeUpdate();
        }
    }
}
