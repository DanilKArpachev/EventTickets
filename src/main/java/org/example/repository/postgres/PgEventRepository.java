package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Event;
import org.example.model.EventFactory;
import org.example.model.EventType;
import org.example.model.Venue;
import org.example.repository.EventRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PgEventRepository implements EventRepository {

    @Override
    public List<Event> findAll() throws SQLException {
        String sql = "SELECT e.id, e.type, e.title, e.description, e.event_date, e.base_price, "
                + "v.id AS venue_id, v.name, v.city, v.address, v.rows_count, v.seats_per_row "
                + "FROM events e JOIN venues v ON v.id = e.venue_id ORDER BY e.event_date";
        List<Event> list = new ArrayList<>();
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                Venue venue = new Venue(rs.getInt("venue_id"), rs.getString("name"), rs.getString("city"),
                        rs.getString("address"), rs.getInt("rows_count"), rs.getInt("seats_per_row"));
                list.add(EventFactory.create(EventType.valueOf(rs.getString("type")), rs.getInt("id"),
                        rs.getString("title"), rs.getString("description"), venue,
                        rs.getTimestamp("event_date").toLocalDateTime(), rs.getBigDecimal("base_price")));
            }
        }
        return list;
    }

    @Override
    public int add(Event event) throws SQLException {
        String insertEvent = "INSERT INTO events (type, title, description, venue_id, event_date, base_price) "
                + "VALUES (?, ?, ?, ?, ?, ?) RETURNING id";
        String insertSeats = "INSERT INTO seats (event_id, row_num, seat_num) "
                + "SELECT ?, r, s FROM generate_series(1, ?) r CROSS JOIN generate_series(1, ?) s ORDER BY r, s";
        try (Connection c = DBConnection.getInstance().connect()) {
            c.setAutoCommit(false);
            try (PreparedStatement e = c.prepareStatement(insertEvent);
                 PreparedStatement s = c.prepareStatement(insertSeats)) {
                e.setString(1, event.getType().name());
                e.setString(2, event.getTitle());
                e.setString(3, event.getDescription());
                e.setInt(4, event.getVenue().getId());
                e.setTimestamp(5, Timestamp.valueOf(event.getDate()));
                e.setBigDecimal(6, event.getBasePrice());
                int id;
                try (ResultSet rs = e.executeQuery()) {
                    rs.next();
                    id = rs.getInt(1);
                }
                s.setInt(1, id);
                s.setInt(2, event.getVenue().getRows());
                s.setInt(3, event.getVenue().getSeatsPerRow());
                s.executeUpdate();
                c.commit();
                return id;
            } catch (SQLException ex) {
                c.rollback();
                throw ex;
            }
        }
    }

    @Override
    public void update(Event event) throws SQLException {
        String sql = "UPDATE events SET type = ?, title = ?, description = ?, event_date = ?, base_price = ? WHERE id = ?";
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, event.getType().name());
            ps.setString(2, event.getTitle());
            ps.setString(3, event.getDescription());
            ps.setTimestamp(4, Timestamp.valueOf(event.getDate()));
            ps.setBigDecimal(5, event.getBasePrice());
            ps.setInt(6, event.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void delete(int id) throws SQLException {
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement("DELETE FROM events WHERE id = ?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }
}
