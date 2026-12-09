package com.airline;

import java.util.ArrayList;

public class AirlineData {
    private ArrayList<Flight> flights;
    private ArrayList<Ticket> tickets;

    public AirlineData(ArrayList<Flight> flights, ArrayList<Ticket> tickets) {
        if (flights == null) {
            throw new IllegalArgumentException("Спиcок рейсов не должен быть null");
        }
        if (tickets == null) {
            throw new IllegalArgumentException("Список билетов не должен быть null");
        }

        this.flights = flights;
        this.tickets = tickets;
    }

    public ArrayList<Flight> getFlights() {
        return flights;
    }

    public ArrayList<Ticket> getTickets() {
        return tickets;
    }
}
