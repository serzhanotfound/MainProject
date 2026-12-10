package com.airline;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.math.BigDecimal;

public class FlightService {
    public Flight createFlight(
            String flightNumber,
            String departureCity,
            String arrivalCity,
            int totalSeats,
            LocalDateTime departureDateTime,
            BigDecimal price,
            LocalDateTime arrivalDateTime) {
        if (departureDateTime == null) {
            throw new IllegalArgumentException(
                    "Дата и время отправления должны быть указаны!");
        }

        if (!departureDateTime.isAfter(LocalDateTime.now())) {
            throw new IllegalArgumentException(
                    "Дата и время вылета должны быть в будущем!");
        }

        return new Flight(
                flightNumber, departureCity, arrivalCity,
                totalSeats, departureDateTime, price, arrivalDateTime);
    }

    public static Flight findFlightByNumber(ArrayList<Flight> flights, String flightNumber) {
        for (Flight flight : flights) {
            if (flight.getFlightNumber().equalsIgnoreCase(flightNumber)) {
                return flight;
            }
        }
        return null;
    }

    public int cancelFlight(Flight flight, ArrayList<Ticket> tickets){
        if(flight == null){
            throw new IllegalArgumentException("Рейс не найден");
        }
        if(tickets == null){
            throw new IllegalArgumentException("Список билетов не указан");
        }
        if(flight.getStatus() == FlightStatus.CANCELLED){
            throw new IllegalStateException("Рейс уже отменен");
        }
        if(!flight.getDepartureTime().isAfter(LocalDateTime.now())){
            throw new IllegalStateException("Время вылета уже наступило"); 
        }
        int cancelledTickets = 0;
        for(Ticket ticket : tickets){
            if(ticket.getFlight() == flight && ticket.getStatus() == TicketStatus.ACTIVE){
                ticket.cancel();
                cancelledTickets++;
            }
        }
        flight.cancel();
        return cancelledTickets;
        
    }
}