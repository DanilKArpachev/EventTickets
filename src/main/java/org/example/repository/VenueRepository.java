package org.example.repository;

import org.example.model.Venue;

import java.sql.SQLException;
import java.util.List;

public interface VenueRepository {
    List<Venue> findAll() throws SQLException;
}
