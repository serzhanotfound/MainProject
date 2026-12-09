package com.airline;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.nio.file.Files;
import java.util.ArrayList;
import java.math.BigDecimal;
import java.util.List;
import java.util.HashSet;
import java.util.Locale;

public class TicketStorage {
    public static void save(Path file, ArrayList<Ticket> tickets) throws IOException {
        
        Files.write(file, toLines(tickets), StandardCharsets.UTF_8);

    }

    public static ArrayList<Ticket> load(Path file, ArrayList<Flight> flights) throws IOException{
        
        return fromLines(Files.readAllLines(file, StandardCharsets.UTF_8), flights);

    }

    public static ArrayList<String> toLines(ArrayList<Ticket> tickets){

        ArrayList<String> data = new ArrayList<>();

        for (Ticket ticket : tickets) {
            data.add(ticket.getTicketNumber());
            data.add(ticket.getFlight().getFlightNumber());
            data.add(String.valueOf(ticket.getSeat().getNumber()));
            data.add(ticket.getPassenger().getFirstName());
            data.add(ticket.getPassenger().getLastName());
            data.add(ticket.getPriceAtPurchase().toPlainString());
            data.add(ticket.getStatus().name());
        }

        return data;
    }

    public static ArrayList<Ticket> fromLines(List<String> lines, ArrayList<Flight> flights){
        ArrayList<Ticket> tickets = new ArrayList<>();
        HashSet<String> ticketNumbers = new HashSet<>();
        HashSet<Seat> activeSeats = new HashSet<>();

        if(lines.size() % 7 != 0){
            throw new IllegalArgumentException("Неверный формат данных!");
        }

        for(int i = 0; i < lines.size(); i += 7){
            String ticketNumber = lines.get(i);
            
            String flightNumber = lines.get(i+1);
            Flight flight = FlightService.findFlightByNumber(flights, flightNumber);
            if(flight == null) {
                throw new IllegalArgumentException("Для билета не найден рейс: " + flightNumber);
            }
            
            int seatNumber = Integer.parseInt(lines.get(i+2));
            Seat seat = flight.findSeatByNumber(seatNumber);
            if (seat == null) {
                throw new IllegalArgumentException(
                        "На рейсе " + flightNumber
                        + " нет места №" + seatNumber);
            }

            String firstName = lines.get(i+3);
            String lastName = lines.get(i+4);
            Passenger passenger = new Passenger(firstName, lastName);

            BigDecimal priceAtPurchase = new BigDecimal(lines.get(i+5));
            TicketStatus status = TicketStatus.valueOf(lines.get(i+6));

            Ticket ticket = Ticket.restore(ticketNumber, flight, passenger, seat, priceAtPurchase, status);

            String normalizedNumber = ticket.getTicketNumber().toUpperCase(Locale.ROOT);
            
            if(!ticketNumbers.add(normalizedNumber)){
                throw new IllegalArgumentException("Повторный номер билета: " + ticket.getTicketNumber());
            }

            if(ticket.getStatus() == TicketStatus.ACTIVE) {
                if(seat.isBooked() || !activeSeats.add(seat)) {
                    throw new IllegalArgumentException("Конфликт действующих билетов: рейс " + flightNumber + ", место №" + seatNumber);
                }
            }

            tickets.add(ticket);
        }
        for(Seat seat : activeSeats) {
            seat.book();
        }
        return tickets;
    }

}
