package com.airline;

import java.nio.file.Path;
import java.sql.SQLException;
import java.util.ArrayList;

public interface AirlineRepository {
    AirlineData load(Path file) throws SQLException;

    void save(Path file, ArrayList<Flight> flights, ArrayList<Ticket> tickets) throws SQLException;    
}
