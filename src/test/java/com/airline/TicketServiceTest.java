package com.airline;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;

public class TicketServiceTest {
    @Test
    void buyingFreeSeatCreatesActiveTicketAndBooksSeat() {

        // Подготовка

        LocalDateTime departure = LocalDateTime.now().plusDays(1);
        Flight flight = new Flight("TEST101", "Алматы", "Астана", 6,
                departure, new BigDecimal("25000.00"), departure.plusHours(2));
        Passenger passenger = new Passenger("Алия", "Омарова");
        TicketService service = new TicketService();
        Seat selectedSeat = flight.findSeatByNumber(2);

        // Действие

        Ticket ticket = service.buyTicket("T1", flight, passenger, 2);

        // Проверка Результата

        assertEquals(TicketStatus.ACTIVE, ticket.getStatus());
        assertSame(selectedSeat, ticket.getSeat());
        assertTrue(selectedSeat.isBooked());

    }

    @Test
    void buyingBookedSeatThrowsException() {

        // Подготовка
        TicketService service = new TicketService();
        LocalDateTime departure = LocalDateTime.now().plusDays(1);
        Flight flight = new Flight("demo111", "KZO", "ALA", 45,
                departure, new BigDecimal("40000.00"), departure.plusHours(3));

        Passenger passenger = new Passenger("GGG", "TripleG");
        Passenger secondPassenger = new Passenger("Dima", "Jorgic");

        Ticket firstTicket = service.buyTicket("T1", flight, passenger, 2);

        assertThrows(SeatAlreadyBookedException.class, () -> service.buyTicket("T2", flight, secondPassenger, 2));

        assertEquals(TicketStatus.ACTIVE, firstTicket.getStatus());
        assertTrue(flight.findSeatByNumber(2).isBooked());
    }

    @Test // после отмены билета место можно купить повторно
    void cancellingTicketAllowsSeatToBePurchasedAgain() {
        LocalDateTime departure = LocalDateTime.now().plusDays(1);

        Flight flight = new Flight(
                "TEST201", "Алматы", "Астана", 6,
                departure, new BigDecimal("25000.00"), departure.plusHours(2));

        Passenger firstPassenger = new Passenger("Алия", "Омарова");
        Passenger secondPassenger = new Passenger("Марат", "Асанов");
        TicketService service = new TicketService();

        Ticket firstTicket = service.buyTicket("T1", flight, firstPassenger, 2);

        firstTicket.cancel();

        assertEquals(TicketStatus.CANCELLED, firstTicket.getStatus());
        assertFalse(flight.findSeatByNumber(2).isBooked());

        Ticket secondTicket = service.buyTicket("T2", flight, secondPassenger, 2);

        assertEquals(TicketStatus.ACTIVE, secondTicket.getStatus());
        assertSame(firstTicket.getSeat(), secondTicket.getSeat());
        assertTrue(secondTicket.getSeat().isBooked());
        assertEquals(TicketStatus.CANCELLED, firstTicket.getStatus());
    }

    @Test // отмена рейса затрагивает только его действующие билеты
    void cancellingFlightCancelsOnlyItsActiveTickets() {
        LocalDateTime departure = LocalDateTime.now().plusDays(1);
        BigDecimal price = new BigDecimal("25000.00");

        Flight flight = new Flight(
                "TEST301", "Алматы", "Астана", 6,
                departure, price, departure.plusHours(2));

        Flight otherFlight = new Flight(
                "TEST302", "Алматы", "Актау", 6,
                departure, price, departure.plusHours(3));

        Passenger passenger = new Passenger("Алия", "Омарова");
        TicketService ticketService = new TicketService();
        FlightService flightService = new FlightService();

        Ticket activeTicket = ticketService.buyTicket(
                "T1", flight, passenger, 1);

        Ticket cancelledTicket = ticketService.buyTicket(
                "T2", flight, passenger, 2);
        cancelledTicket.cancel();

        Ticket otherFlightTicket = ticketService.buyTicket(
                "T3", otherFlight, passenger, 1);

        ArrayList<Ticket> tickets = new ArrayList<>();
        tickets.add(activeTicket);
        tickets.add(cancelledTicket);
        tickets.add(otherFlightTicket);

        int cancelledCount = flightService.cancelFlight(flight, tickets);

        assertEquals(1, cancelledCount);
        assertEquals(FlightStatus.CANCELLED, flight.getStatus());

        assertEquals(TicketStatus.CANCELLED, activeTicket.getStatus());
        assertEquals(TicketStatus.CANCELLED, cancelledTicket.getStatus());
        assertFalse(flight.findSeatByNumber(1).isBooked());
        assertFalse(flight.findSeatByNumber(2).isBooked());

        assertEquals(FlightStatus.SCHEDULED, otherFlight.getStatus());
        assertEquals(TicketStatus.ACTIVE, otherFlightTicket.getStatus());
        assertTrue(otherFlight.findSeatByNumber(1).isBooked());
    }

    @Test //покупка на отменённый рейс запрещена.
    void buyingTicketForCancelledFlightThrowsException() {
        LocalDateTime departure = LocalDateTime.now().plusDays(1);

        Flight flight = new Flight(
                "TEST401", "Алматы", "Астана", 6,
                departure, new BigDecimal("25000.00"),
                departure.plusHours(2));

        Passenger passenger = new Passenger("Алия", "Омарова");
        TicketService ticketService = new TicketService();
        FlightService flightService = new FlightService();

        flightService.cancelFlight(flight, new ArrayList<>());

        assertThrows(IllegalStateException.class, () -> ticketService.buyTicket("T1", flight, passenger, 1));

        assertEquals(FlightStatus.CANCELLED, flight.getStatus());
        assertFalse(flight.findSeatByNumber(1).isBooked());
    }
}
