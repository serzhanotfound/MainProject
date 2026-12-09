package com.airline;
import java.math.BigDecimal;

public class Ticket {
    private String ticketNumber;
    private Flight flight;
    private Passenger passenger;
    private Seat seat;
    private TicketStatus status = TicketStatus.ACTIVE;
    private BigDecimal priceAtPurchase;

    public Ticket(String ticketNumber, Flight flight, Passenger passenger, Seat seat) {
        if (ticketNumber == null || ticketNumber.isBlank()) {
            throw new IllegalArgumentException("Номер билета не должно быть пустым");
        }
        if (flight == null) {
            throw new IllegalArgumentException("Рейс не должно быть пустым");
        }
        if (passenger == null) {
            throw new IllegalArgumentException("Пассажир должен быть указан");
        }
        if (seat == null) {
            throw new IllegalArgumentException("Место должно быть указан");
        }
        if (flight.findSeatByNumber(seat.getNumber()) != seat) {
            throw new IllegalArgumentException("Место не принадлежит указанному рейсу!");
        }

        this.ticketNumber = ticketNumber.strip();
        this.flight = flight;
        this.passenger = passenger;
        this.seat = seat;
        this.priceAtPurchase = flight.getPrice();
    }

    @Override
    public String toString() {
        return "Билет: " + ticketNumber +
                " | Рейс: " + flight.getFlightNumber() +
                " | Пассажир: " + passenger +
                " | Место: " + seat.getNumber() +
                " | Цена: " + priceAtPurchase +
                " | Статус: " + status;

    }

    public void cancel() {
        if (status == TicketStatus.CANCELLED) {
            throw new IllegalStateException("Билет уже отменен");
        }
        seat.release();
        status = TicketStatus.CANCELLED;
    }

    public String getTicketNumber() {
        return ticketNumber;
    }

    public Flight getFlight() {
        return flight;
    }

    public Passenger getPassenger() {
        return passenger;
    }

    public Seat getSeat() {
        return seat;
    }

    public TicketStatus getStatus() {
        return status;
    }

    public BigDecimal getPriceAtPurchase() {
        return priceAtPurchase;
    }

    public static Ticket restore(String ticketNumber, Flight flight, Passenger passenger, Seat seat, BigDecimal priceAtPurchase, TicketStatus status) {
        if (priceAtPurchase == null || priceAtPurchase.compareTo(BigDecimal.ZERO) <= 0 || priceAtPurchase.scale() > 2) {
            throw new IllegalArgumentException("Укажите положительную цену с не более чем двумя знаками после точки.");
        }

        if(status == null){
            throw new IllegalArgumentException("Статус указан не верно");
        }
        
        Ticket ticket = new Ticket(ticketNumber, flight, passenger, seat);

        ticket.priceAtPurchase = priceAtPurchase.setScale(2);
        ticket.status = status;

        return ticket;
    }
}