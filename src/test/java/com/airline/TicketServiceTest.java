package com.airline;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class TicketServiceTest {
    @Test
    void buyingFreeSeatCreatesActiveTicketAndBooksSeat() {
        
        //Подготовка

        LocalDateTime departure = LocalDateTime.now().plusDays(1);
        Flight flight = new Flight("TEST101", "Алматы", "Астана", 6,
                departure, new BigDecimal("25000.00"), departure.plusHours(2));
        Passenger passenger = new Passenger("Алия", "Омарова");
        TicketService service = new TicketService();
        Seat selectedSeat = flight.findSeatByNumber(2);

        //Действие

        Ticket ticket = service.buyTicket("T1", flight, passenger, 2);

        //Проверка Результата

        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());
        assertSame(selectedSeat, ticket.getSeat());
        assertTrue(selectedSeat.isBooked());

    }

    @Test
    void buyingBookedSeatThrowsException(){
        
        //Подготовка
        TicketService service = new TicketService();
        LocalDateTime departure = LocalDateTime.now().plusDays(1);
        Flight flight = new Flight("demo111", "KZO", "ALA", 45, 
                                    departure, new BigDecimal("40000.00"), departure.plusHours(3));

        Passenger passenger = new Passenger("GGG", "TripleG");
        Passenger secondPassenger = new Passenger("Dima", "Jorgic");

        Ticket firstTicket = service.buyTicket("T1", flight, passenger, 2);

        assertThrows(IllegalStateException.class, () ->
        service.buyTicket("T2", flight, secondPassenger, 2));
        
        assertEquals(TicketStatus.ACTIVE, firstTicket.getStatus());
        assertTrue(flight.findSeatByNumber(2).isBooked());
    }
}
