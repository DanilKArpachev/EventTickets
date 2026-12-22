package org.example.repository.postgres;

import org.example.db.DBConnection;
import org.example.model.Venue;
import org.example.repository.VenueRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PgVenueRepository implements VenueRepository {

    @Override
    public List<Venue> findAll() throws SQLException {
        String sql = "SELECT id, name, city, address, rows_count, seats_per_row FROM venues ORDER BY name";
        List<Venue> list = new ArrayList<>();
        try (Connection c = DBConnection.getInstance().connect();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Venue(rs.getInt("id"), rs.getString("name"), rs.getString("city"),
                        rs.getString("address"), rs.getInt("rows_count"), rs.getInt("seats_per_row")));
            }
        }
        return list;
    }
}
